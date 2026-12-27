package com.portales.demo.controller;

import com.portales.demo.models.PortalJson;
import com.portales.demo.service.RutaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RutaController {

    @Autowired
    private RutaService rutaService;

    @GetMapping("/rutas/{mapaActual}/{zonaActual}/{mapaDestino}/{zonaDestinos}")
    public List<String> buscarZona(@PathVariable String mapaActual, @PathVariable int zonaActual,
                           @PathVariable String mapaDestino, @PathVariable int zonaDestinos){
        return rutaService.buscarRutaMasCorta(mapaActual, zonaActual, mapaDestino, zonaDestinos);
    }

    @GetMapping("/zonas/{mapa}/{zona}")
    public ResponseEntity<PortalJson> obtenerZona(@PathVariable String mapa, @PathVariable int zona) {
        PortalJson encontrada = rutaService.obtenerZona(mapa, zona);
        if (encontrada == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(encontrada);
    }
}
