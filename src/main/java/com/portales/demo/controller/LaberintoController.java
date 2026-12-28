package com.portales.demo.controller;

import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

@RestController
@RequestMapping("/laberinto")
public class LaberintoController {

    private static final Logger log = LoggerFactory.getLogger(LaberintoController.class);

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

    @PostMapping("/aviso")
    public String recibirAviso(@RequestBody AvisoRequest aviso) {
        String linea = LocalDateTime.now() + " - " + aviso.getMapa() + " - zona " + aviso.getZona()
                + (tieneCuentas(aviso) ? " - cuentas " + aviso.getCuentaIds() : " - sin cuenta destino");
        avisos.add(linea);
        log.info("Aviso Laberinto: {}", linea);

        if (!tieneCuentas(aviso)) {
            log.warn("Aviso sin cuentaIds: se anota pero no se reenvia a ninguna PC.");
            return "ok (anotado, sin cuenta destino, no reenviado)";
        }

        List<String> resultados = new ArrayList<>();
        for (String cuentaId : aviso.getCuentaIds()) {
            resultados.add(reenviarACuenta(cuentaId, aviso));
        }
        return "ok | " + String.join(" | ", resultados);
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

    @GetMapping("/avisos")
    public List<String> listarAvisos() {
        return avisos;
    }

    @Setter
    @Getter
    public static class AvisoRequest {
        private String mapa;
        private int zona;
        // Cuentas destino explicitas (no se reenvia a todas por defecto).
        private List<String> cuentaIds;
    }
}
