package com.portales.demo.service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import com.portales.demo.models.Estado;
import com.portales.demo.models.Paso;
import com.portales.demo.models.Portal;
import com.portales.demo.models.PortalJson;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;



@Service
public class RutaService {
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final String url = "mapas/";
    private static final List<String> listaMapas = Arrays.asList("alcyone",
            "aquila",
            "atlasA",
            "atlasB",
            "atlasC",
            "auriga",
            "bootes",
            "cygni",
            "eridani",
            "helvetios",
            "maia",
            "orion",
            "persei",
            "sadatoni",
            "sirius",
            "volantis"
    );

    private final List<PortalJson> mapas = listaMapas();

    public PortalJson obtenerZona(String mapa, int zona) {
        return mapas.stream()
                .filter(m -> m.getMapa().equalsIgnoreCase(mapa) && m.getNumeroZona() == zona)
                .findFirst()
                .orElse(null);
    }

    public List<String> buscarRutaMasCorta(
            String mapaInicio,
            int zonaInicio,
            String mapaDestino,
            int zonaDestino
    ) {
        Queue<Estado> cola = new LinkedList<>();
        Set<Estado> visitados = new HashSet<>();
        Map<Estado, Paso> padre = new HashMap<>();

        Estado inicio = new Estado(mapaInicio, zonaInicio);
        Estado destino = new Estado(mapaDestino, zonaDestino);

        cola.add(inicio);
        visitados.add(inicio);

        while (!cola.isEmpty()) {
            Estado actual = cola.poll();

            // 🎯 EN CUANTO LLEGAMOS → CORTAMOS
            if (actual.equals(destino)) {
                return reconstruirRuta(padre, destino);
            }

            mapas.stream()
                    .filter(m -> m.getMapa().equalsIgnoreCase(actual.getMapa())
                            && m.getNumeroZona() == actual.getZona())
                    .findFirst()
                    .ifPresent(mapaZona -> {
                        for (Portal p : mapaZona.getListPortales()) {

                            Estado siguiente = new Estado(
                                    p.getNamePortal(),
                                    p.getIrZona()
                            );

                            if (!visitados.contains(siguiente)) {
                                visitados.add(siguiente);
                                padre.put(siguiente, new Paso(actual, p));
                                cola.add(siguiente);
                            }
                        }
                    });
        }

        return List.of(); // ❌ no hay ruta
    }

    private static void encontrarMapa(List<PortalJson> listaMapas){
        String mapaActual = "Atlas a";
        int zonaActual = 0;

        String irMapa = "Atlas c";
        int irZona = 0;

        //encontrar el mapa actual
        listaMapas.stream().filter(en->en.getMapa().equalsIgnoreCase(mapaActual) && en.getNumeroZona() == zonaActual ).findFirst().ifPresent(inicio->{
           inicio.getListPortales().forEach(portal -> {
               if (portal.getNamePortal().equalsIgnoreCase(irMapa)) {
                   List<PortalJson> lsto = listaMapas.stream().filter(ir-> ir.getMapa().equalsIgnoreCase(irMapa) && ir.getNumeroZona() == irZona).toList();


               }
           });
        });

    }




    private List<String> reconstruirRuta(
            Map<Estado, Paso> padre,
            Estado destino
    ) {
        List<String> ruta = new ArrayList<>();
        Estado actual = destino;

        while (padre.containsKey(actual)) {
            Paso paso = padre.get(actual);
            ruta.add(
                    paso.anterior +
                            " --(Portal " + paso.portal.getNumeroPortal() +
                            " · " + paso.portal.getDescPortal() + ")--> " +
                            actual
            );
            actual = paso.anterior;
        }

        Collections.reverse(ruta);
        return ruta;
    }


    private static List<PortalJson> listaMapas(){

        List<String> listaMapaCompletop = listaMapas.stream().map(mapa-> url.concat(mapa).concat("/").concat(mapa)).toList();

        List<String> completandoMapa = new ArrayList<>();

        for (String s : listaMapaCompletop) {
            for (int j = 0; j < 4; j++) {
                String termina = s.concat("Zona").concat(j + ".js");

                completandoMapa.add(termina);
            }
        }
        // Localizar el archivo dentro de resources
        List<PortalJson> listaDejson = completandoMapa.stream().map(ruta->{
            InputStream inStream;
            try {
                inStream = new ClassPathResource(ruta).getInputStream();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            return inStream;
        }).map(mpa->{
            PortalJson portalJson;
            try {
                portalJson =  mapper.readValue(mpa, PortalJson.class);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return portalJson;
        }).toList();

        return listaDejson;

    }

    private void otroEjemplo(){
        Set<String> mapasIngresados = new HashSet<>();
        List<String> listaMapaCompletop = listaMapas.stream().map(mapa-> url.concat(mapa).concat("/").concat(mapa)).toList();

        List<String> completandoMapa = new ArrayList<>();

        for (String s : listaMapaCompletop) {
            for (int j = 0; j < 4; j++) {
                String termina = s.concat("Zona").concat(j + ".js");

                completandoMapa.add(termina);
            }
        }
        // Localizar el archivo dentro de resources
        List<PortalJson> listaDejson = completandoMapa.stream().map(ruta->{
            InputStream inStream;
            try {
                inStream = new ClassPathResource(ruta).getInputStream();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            return inStream;
        }).map(mpa->{
            PortalJson portalJson;
            try {
                portalJson =  mapper.readValue(mpa, PortalJson.class);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return portalJson;
        }).toList();

        for (String s : listaMapaCompletop) {
            for (int j = 0; j < 4; j++) {
                String termina = s.concat("Zona").concat(j + ".js");

                completandoMapa.add(termina);
            }
        }

        AtomicInteger count = new AtomicInteger();
        listaMapas.forEach(f->{

            if("atlasA".equals(f)){
                f = "atlas A";
            }
            if("atlasB".equals(f)){
                f = "atlas b";
            }
            if("atlasC".equals(f)){
                f = "atlas c";
            }
            String finalF = f;
            List<PortalJson> por = listaDejson.stream().filter(en-> en.getMapa().equals(finalF)).toList();
            String nombreCar = f.concat(count.get()+"").concat(".js");
            String finalF1 = f;
            String finalF2 = f;
            por.forEach(p->{

                if(p.getMapa().equals("atlas a")){

                }
                StringBuilder stringBuilder = new StringBuilder("const zona0 = {")
                        .append("nombreZona: ")
                        .append("\"")
                        .append(p.getNombreZona())
                        .append("\"")

                        .append(",")
                        .append("numeroZona:")
                        .append("\"")
                        .append(p.getNumeroZona())
                        .append("\"")
                        .append(",")
                        .append("listPortales: ")
                        .append("[");

                // es el mapa en el que inciaremos  Aquila seria P este mapa es el inicio
                // portal es el portal que obtendremos para iniciar aqui portal seria orion zona 4 que seria el mapa donde buscaremos
                //porJson deberiamos obtener el mapa en donde vamos a buscar

                //elejirPortal obtener el porter donde apareceremos en el portal

                for (int i = 0; i < p.getListPortales().size(); i++) {

                    Portal portal = p.getListPortales().get(i);
                    if(portal.getAparecerPortal() != 0){
                        return;
                    }
                    if (i == 1 && finalF2.equals("bootes")){

                    }
                    Optional<PortalJson> porJson  = listaDejson.stream()
                            .filter(buscarIrZona->buscarIrZona.getMapa().equalsIgnoreCase(portal.getNamePortal()) &&
                                    buscarIrZona.getNumeroZona() == (portal.getIrZona()-1))
                            .findFirst();

                    if(porJson.isPresent()){
                        List<Portal> elejirPortal = porJson.get().getListPortales().
                                stream().filter(siEs-> siEs.getNamePortal().equals(finalF1)).toList();
                        stringBuilder.append("{")
                                .append("namePortal:")
                                .append("\"")
                                .append(portal.getNamePortal())
                                .append("\"")
                                .append(",")
                                .append("numeroPortal:")
                                .append("\"")
                                .append(portal.getNumeroPortal())
                                .append("\"")
                                .append(",")
                                .append("descPortal:")
                                .append("\"")
                                .append(portal.getDescPortal())
                                .append("\"")
                                .append(",")
                                .append("irZona:")
                                .append("\"")
                                .append(portal.getIrZona())
                                .append("\"")
                                .append(",")
                                .append("aparecerPortal:")
                                .append("\"");

                        int portalEncontrado = 0;
                        if(elejirPortal.size() == 1 ){
                            portalEncontrado = elejirPortal.get(0).getNumeroPortal();
                            elejirPortal.get(0).setAparecerPortal(portalEncontrado);
                        }
                        stringBuilder.append(portalEncontrado)
                                .append("\"")
                                .append(i == 3 ? "}" : "},");
                    }

                }
                stringBuilder.append("]};");
                stringBuilder.append("export default zona");
                stringBuilder.append(count.get())
                        .append(";");

                File file2 = new File("src/main/resources/mapaConvert/".concat(finalF1).concat("Zona").concat(count.get()+".js"));
                try {
                    mapper.writeValue(file2, stringBuilder.toString());
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                count.getAndIncrement();
                if(count.get() == 4){
                    count.set(0);
                }


            });

            System.out.println(por);
        });


        listaDejson.forEach(mapa->{
            System.out.println(mapa.getMapa() +" \r" );
            System.out.println(mapa );
            System.out.println(" \r" );
        });
    }

}
