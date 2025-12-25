package com.portales.demo.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Estado {

    String mapa;
    int zona;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Estado)) return false;
        Estado estado = (Estado) o;
        return zona == estado.zona && mapa.equalsIgnoreCase(estado.mapa);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mapa.toLowerCase(), zona);
    }

    @Override
    public String toString() {
        return mapa + " - Zona " + zona;
    }
}
