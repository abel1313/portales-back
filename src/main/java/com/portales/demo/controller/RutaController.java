    package com.portales.demo.controller;

    import com.portales.demo.service.RutaService;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.PathVariable;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RestController;

    import java.util.List;

    @RestController
    @RequestMapping("/rutas")
    public class RutaController {

        @Autowired
        private RutaService rutaService;

        @GetMapping("{mapaActual}/{zonaActual}/{mapaDestino}/{zonaDestinos}")
        public List<String> buscarZona(@PathVariable String mapaActual, @PathVariable int zonaActual,
                               @PathVariable String mapaDestino, @PathVariable int zonaDestinos){
            return rutaService.buscarRutaMasCorta(mapaActual, zonaActual, mapaDestino, zonaDestinos);
        }
    }
