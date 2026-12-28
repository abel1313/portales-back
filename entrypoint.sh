#!/bin/sh
set -e

# Arranca tailscaled en modo userspace-networking (sin TUN/NET_ADMIN, como
# requieren la mayoria de plataformas tipo Render). Expone un proxy HTTP/SOCKS5
# local en el puerto 1055 para las llamadas salientes hacia la tailnet.
STATE_DIR=/tmp/tailscale
mkdir -p "$STATE_DIR"
LOG_FILE="$STATE_DIR/tailscaled.log"
UP_RESULT_FILE="$STATE_DIR/up-result.txt"

{
  echo "=== arranque $(date -u) ==="
  if [ -z "$TS_AUTHKEY" ]; then
    echo "TS_AUTHKEY: NO configurada (vacia)"
  else
    echo "TS_AUTHKEY: configurada (longitud ${#TS_AUTHKEY} caracteres, empieza con ${TS_AUTHKEY%"${TS_AUTHKEY#??????????}"})"
  fi
} > "$UP_RESULT_FILE"

tailscaled \
  --tun=userspace-networking \
  --socks5-server=localhost:1055 \
  --outbound-http-proxy-listen=localhost:1055 \
  --state="$STATE_DIR/tailscaled.state" \
  > "$LOG_FILE" 2>&1 &

TAILSCALED_PID=$!

# Esperar a que el daemon levante el socket de control
for i in $(seq 1 20); do
  if tailscale status >/dev/null 2>&1; then
    break
  fi
  sleep 0.5
done

if [ -z "$TS_AUTHKEY" ]; then
  echo "AVISO: TS_AUTHKEY no esta configurada; este contenedor NO se unira a la tailnet." | tee -a "$UP_RESULT_FILE"
else
  echo "Ejecutando 'tailscale up'..." >> "$UP_RESULT_FILE"
  if tailscale up --authkey="$TS_AUTHKEY" --hostname="portales-back-render" --accept-dns=false >> "$UP_RESULT_FILE" 2>&1; then
    echo "tailscale up: EXITO" >> "$UP_RESULT_FILE"
  else
    echo "tailscale up: FALLO (exit $?)" >> "$UP_RESULT_FILE"
  fi
  echo "--- tailscale status tras 'up' ---" >> "$UP_RESULT_FILE"
  tailscale status >> "$UP_RESULT_FILE" 2>&1 || true
  cat "$UP_RESULT_FILE"
fi

# Arrancar la aplicacion Java. Queda corriendo en primer plano (proceso 1 logico).
exec java -jar app.jar
