package com.portales.demo.models;

import lombok.*;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PortalJson {



    private String mapa;
    private String nombreZona;
    private int numeroZona;
    private List<Portal> listPortales;


    @Override
    public String toString() {
        return "PortalJson{" +
                "nombreZona='" + nombreZona + '\'' +
                ", numeroZona=" + numeroZona +
                ", listPortales=" + listPortales +
                '}';
    }
}
