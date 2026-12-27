#!/bin/sh
set -e

# Arranca tailscaled en modo userspace-networking (sin TUN/NET_ADMIN, como
# requieren la mayoria de plataformas tipo Render). Expone un proxy HTTP/SOCKS5
# local en el puerto 1055 para las llamadas salientes hacia la tailnet.
STATE_DIR=/tmp/tailscale
mkdir -p "$STATE_DIR"

tailscaled \
  --tun=userspace-networking \
  --socks5-server=localhost:1055 \
  --outbound-http-proxy-listen=localhost:1055 \
  --state="$STATE_DIR/tailscaled.state" \
  &

TAILSCALED_PID=$!

# Esperar a que el daemon levante el socket de control
for i in $(seq 1 20); do
  if tailscale status >/dev/null 2>&1; then
    break
  fi
  sleep 0.5
done

if [ -z "$TS_AUTHKEY" ]; then
  echo "AVISO: TS_AUTHKEY no esta configurada; este contenedor NO se unira a la tailnet."
else
  tailscale up --authkey="$TS_AUTHKEY" --hostname="portales-back-render" --accept-dns=false || {
    echo "ERROR: fallo 'tailscale up'. Revisa TS_AUTHKEY."
  }
  echo "--- tailscale status ---"
  tailscale status || true
fi

# Arrancar la aplicacion Java. Queda corriendo en primer plano (proceso 1 logico).
exec java -jar app.jar
