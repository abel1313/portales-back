package com.portales.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetSocketAddress;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Prueba de conectividad real desde este servidor (Render) hacia PC1/PC2
 * por la tailnet, usando el proxy local que levanta tailscaled en modo
 * userspace-networking (ver entrypoint.sh). Solo lectura, sin autenticacion
 * ni efectos: sirve para confirmar que la red llega antes de construir la
 * parte que si controla cuentas.
 */
@RestController
@RequestMapping("/diagnostico")
public class DiagnosticoController {

    private static final String PC1_URL = "http://100.97.255.30:8080/";
    private static final String PC2_URL = "http://100.117.25.124:8080/";

    @GetMapping("/tailscale")
    public Map<String, String> probarTailscale() {
        Map<String, String> resultado = new LinkedHashMap<>();
        resultado.put("pc1 (100.97.255.30:8080)", probar(PC1_URL));
        resultado.put("pc2 (100.117.25.124:8080)", probar(PC2_URL));
        return resultado;
    }

    @GetMapping("/tailscale-status")
    public String estadoTailscale() {
        try {
            Process p = new ProcessBuilder("tailscale", "status")
                    .redirectErrorStream(true)
                    .start();
            boolean termino = p.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            String salida = new String(p.getInputStream().readAllBytes());
            if (!termino) {
                p.destroyForcibly();
                return "TIMEOUT esperando 'tailscale status'. Salida parcial: " + salida;
            }
            return "exit=" + p.exitValue() + "\n" + salida;
        } catch (Exception e) {
            return "ERROR ejecutando 'tailscale status': " + e.getClass().getSimpleName() + " - " + e.getMessage();
        }
    }

    @GetMapping("/tailscale-log")
    public String logArranqueTailscale() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== /tmp/tailscale/up-result.txt ===\n");
        sb.append(leerArchivo("/tmp/tailscale/up-result.txt"));
        sb.append("\n\n=== /tmp/tailscale/tailscaled.log (ultimas lineas) ===\n");
        sb.append(leerArchivo("/tmp/tailscale/tailscaled.log"));
        return sb.toString();
    }

    private String leerArchivo(String ruta) {
        try {
            java.nio.file.Path path = java.nio.file.Path.of(ruta);
            if (!java.nio.file.Files.exists(path)) {
                return "(no existe: " + ruta + ")";
            }
            return java.nio.file.Files.readString(path);
        } catch (Exception e) {
            return "ERROR leyendo " + ruta + ": " + e.getMessage();
        }
    }

    private String probar(String url) {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .proxy(ProxySelector.of(new InetSocketAddress("127.0.0.1", 1055)))
                    .connectTimeout(Duration.ofSeconds(8))
                    .build();
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(8))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String cuerpo = response.body();
            String recorte = cuerpo.length() > 200 ? cuerpo.substring(0, 200) + "..." : cuerpo;
            return "HTTP " + response.statusCode() + " | body: " + recorte;
        } catch (Exception e) {
            return "ERROR: " + e.getClass().getSimpleName() + " - " + e.getMessage();
        }
    }
}
