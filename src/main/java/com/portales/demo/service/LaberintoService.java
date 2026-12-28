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
import java.util.concurrent.CompletableFuture;

/**
 * Logica de negocio de los avisos del Laberinto congelado: los anota y
 * reenvia el mapa/zona a TODAS las cuentas conocidas (PC1 y PC2) por el
 * proxy local de tailscaled. Las 9 cuentas y sus UUID reales (verificados
 * en vivo contra la API de cada PC, no inventados) estan fijas en CUENTAS;
 * si el request trae cuentaIds (nombres) explicitas, filtra solo esas.
 */
@Service
public class LaberintoService {

    private static final Logger log = LoggerFactory.getLogger(LaberintoService.class);

    private enum Pc { UNO, DOS }

    private record CuentaDestino(String nombre, String uuid, Pc pc) {}

    // Lista fija, verificada en vivo contra la API de cada PC (no son nombres
    // usados como id; el endpoint real exige el UUID de la cuenta).
    private static final List<CuentaDestino> CUENTAS = List.of(
            new CuentaDestino("BOTG", "e6d64215-9cc6-4db9-a143-a5e57a6067df", Pc.UNO),
            new CuentaDestino("CUENTA001", "5de12478-26b5-4290-87b6-f3e66962a4e3", Pc.UNO),
            new CuentaDestino("CUENTAFULL", "5393f060-ebb8-4b80-8ba4-34ed132192cd", Pc.UNO),
            new CuentaDestino("CUENTAH", "70337cc8-1678-4841-b6ed-ac119f6e2f75", Pc.UNO),
            new CuentaDestino("CUENTAS", "93c7e75f-d386-4e0c-a67b-ace2ed5460db", Pc.UNO),
            new CuentaDestino("ABELITO13", "8fae64ce-08a3-4345-9b70-55e97acea780", Pc.DOS),
            new CuentaDestino("BOTZ", "5645d6c1-0cb5-4e69-bc50-260fba97b55f", Pc.DOS),
            new CuentaDestino("LAUNCHDOSASTER", "7a6acb77-7e0b-43c2-9a87-6ca14898787d", Pc.DOS),
            new CuentaDestino("PAPIYEISON", "530a39d6-cc63-4d5a-9f47-d656ce2f5aad", Pc.DOS)
    );

    // Anotado simple en memoria (texto plano), mientras se define algo mas duradero.
    private final List<String> avisos = Collections.synchronizedList(new ArrayList<>());

    @Value("${PC1_DESTINO_TOKEN:}")
    private String pc1Token;

    @Value("${PC2_DESTINO_TOKEN:}")
    private String pc2Token;

    private static final String PC1_BASE = "http://100.97.255.30:8080";
    private static final String PC2_BASE = "http://100.117.25.124:8080";

    public String procesarAviso(AvisoRequest aviso) {
        List<CuentaDestino> destinos = tieneCuentas(aviso) ? filtrarPorNombre(aviso.getCuentaIds()) : CUENTAS;

        String linea = LocalDateTime.now() + " - " + aviso.getMapa() + " - zona " + aviso.getZona()
                + " - cuentas " + destinos.stream().map(CuentaDestino::nombre).toList();
        avisos.add(linea);
        log.info("Aviso Laberinto: {}", linea);

        // En paralelo para que la latencia total sea la del mas lento, no la suma de las 9.
        List<CompletableFuture<String>> futuros = destinos.stream()
                .map(c -> CompletableFuture.supplyAsync(() -> reenviarACuenta(c, aviso)))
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

    private List<CuentaDestino> filtrarPorNombre(List<String> nombres) {
        List<String> buscados = nombres.stream().map(String::toUpperCase).toList();
        return CUENTAS.stream().filter(c -> buscados.contains(c.nombre().toUpperCase())).toList();
    }

    private String reenviarACuenta(CuentaDestino cuenta, AvisoRequest aviso) {
        boolean esPc1 = cuenta.pc() == Pc.UNO;
        String base = esPc1 ? PC1_BASE : PC2_BASE;
        String token = esPc1 ? pc1Token : pc2Token;
        String url = base + "/api/cuentas/" + cuenta.uuid() + "/laberinto/destino-externo";
        String mapaNormalizado = aviso.getMapa() == null ? "" : aviso.getMapa().toLowerCase();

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
                            "{\"mapa\":\"" + mapaNormalizado + "\",\"zona\":" + aviso.getZona() + "}"))
                    .build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            log.info("Reenviado a {} ({}): url={} HTTP {} - {}", cuenta.nombre(), cuenta.uuid(), url, resp.statusCode(), resp.body());
            return cuenta.nombre() + ": HTTP " + resp.statusCode() + " url=" + url + " body=" + resp.body();
        } catch (Exception e) {
            log.error("Error reenviando aviso a {} ({}): url={} {}", cuenta.nombre(), cuenta.uuid(), url, e.toString());
            return cuenta.nombre() + ": ERROR " + e.getClass().getSimpleName() + " url=" + url;
        }
    }
}
