package com.portales.demo.service;

import com.portales.demo.models.AvisoRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.InetSocketAddress;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Logica de negocio de los avisos del Laberinto congelado: los anota y
 * reenvia el mapa/zona a TODAS las cuentas conocidas (PC1 y PC2) por el
 * proxy local de tailscaled. Si el request trae cuentaIds explicitas, se
 * usan solo esas (por si hace falta mandarlo a una cuenta en particular);
 * si no trae nada (caso normal desde el front), se manda a todas.
 */
@Service
public class LaberintoService {

    private static final Logger log = LoggerFactory.getLogger(LaberintoService.class);

    // Anotado simple en memoria (texto plano), mientras se define algo mas duradero.
    private final List<String> avisos = Collections.synchronizedList(new ArrayList<>());

    @Value("${PC1_DESTINO_TOKEN:}")
    private String pc1Token;

    @Value("${PC2_DESTINO_TOKEN:}")
    private String pc2Token;

    private static final String PC1_BASE = "http://100.97.255.30:8080";
    private static final String PC2_BASE = "http://100.117.25.124:8080";

    // Tabla fija cuenta -> PC. IDs en mayuscula para comparar sin importar
    // como los mande el front.
    private static final Map<String, String> CUENTA_A_PC = Map.ofEntries(
            Map.entry("BOTG", "PC1"),
            Map.entry("CUENTA001", "PC1"),
            Map.entry("CUENTAFULL", "PC1"),
            Map.entry("CUENTAH", "PC1"),
            Map.entry("CUENTAS", "PC1"),
            Map.entry("ABELITO13", "PC2"),
            Map.entry("BOTZ", "PC2"),
            Map.entry("LAUNCHDOSASTER", "PC2"),
            Map.entry("PAPIYEISON", "PC2")
    );

    public String procesarAviso(AvisoRequest aviso) {
        List<String> destinos = tieneCuentas(aviso) ? aviso.getCuentaIds() : new ArrayList<>(CUENTA_A_PC.keySet());

        String linea = LocalDateTime.now() + " - " + aviso.getMapa() + " - zona " + aviso.getZona()
                + " - cuentas " + destinos;
        avisos.add(linea);
        log.info("Aviso Laberinto: {}", linea);

        // En paralelo para que la latencia total sea la del mas lento, no la suma de las 9.
        List<CompletableFuture<String>> futuros = destinos.stream()
                .map(cuentaId -> CompletableFuture.supplyAsync(() -> reenviarACuenta(cuentaId, aviso)))
                .toList();

        List<String> resultados = futuros.stream().map(CompletableFuture::join).toList();
        return "ok | " + String.join(" | ", resultados);
    }

    public List<String> listarAvisos() {
        return avisos;
    }

    private boolean tieneCuentas(AvisoRequest aviso) {
        return aviso.getCuentaIds() != null && !aviso.getCuentaIds().isEmpty();
    }

    private String reenviarACuenta(String cuentaId, AvisoRequest aviso) {
        String pc = CUENTA_A_PC.get(cuentaId.toUpperCase());
        if (pc == null) {
            log.warn("Cuenta '{}' no reconocida en la tabla PC1/PC2, no se reenvia.", cuentaId);
            return cuentaId + ": cuenta no reconocida";
        }

        boolean esPc1 = "PC1".equals(pc);
        String base = esPc1 ? PC1_BASE : PC2_BASE;
        String token = esPc1 ? pc1Token : pc2Token;
        String url = base + "/api/cuentas/" + cuentaId + "/laberinto/destino-externo";

        try {
            HttpClient client = HttpClient.newBuilder()
                    .proxy(ProxySelector.of(new InetSocketAddress("127.0.0.1", 1055)))
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            "{\"mapa\":\"" + aviso.getMapa() + "\",\"zona\":" + aviso.getZona() + "}"))
                    .build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            log.info("Reenviado a {}: HTTP {} - {}", cuentaId, resp.statusCode(), resp.body());
            return cuentaId + ": HTTP " + resp.statusCode();
        } catch (Exception e) {
            log.error("Error reenviando aviso a {}: {}", cuentaId, e.toString());
            return cuentaId + ": ERROR " + e.getClass().getSimpleName();
        }
    }
}
