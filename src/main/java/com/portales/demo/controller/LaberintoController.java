package com.portales.demo.controller;

import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/laberinto")
public class LaberintoController {

    private static final Logger log = LoggerFactory.getLogger(LaberintoController.class);

    // Anotado simple en memoria (texto plano), mientras se define algo mas duradero.
    private final List<String> avisos = Collections.synchronizedList(new ArrayList<>());

    @PostMapping("/aviso")
    public String recibirAviso(@RequestBody AvisoRequest aviso) {
        String linea = LocalDateTime.now() + " - " + aviso.getMapa() + " - zona " + aviso.getZona();
        avisos.add(linea);
        log.info("Aviso Laberinto: {}", linea);
        return "ok";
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
    }
}
