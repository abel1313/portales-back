package com.portales.demo.controller;

import com.portales.demo.models.AvisoRequest;
import com.portales.demo.service.LaberintoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/laberinto")
public class LaberintoController {

    @Autowired
    private LaberintoService laberintoService;

    @PostMapping("/aviso")
    public String recibirAviso(@RequestBody AvisoRequest aviso) {
        return laberintoService.procesarAviso(aviso);
    }

    @GetMapping("/avisos")
    public List<String> listarAvisos() {
        return laberintoService.listarAvisos();
    }
}
