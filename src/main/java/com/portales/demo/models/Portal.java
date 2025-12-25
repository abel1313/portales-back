package com.portales.demo.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Setter
@NoArgsConstructor
@Getter
@AllArgsConstructor
public class Portal {

    private String namePortal;
    private int numeroPortal;
    private String descPortal;
    private int irZona;
    private int aparecerPortal;


    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        if (!super.equals(object)) return false;
        Portal portal = (Portal) object;
        return java.util.Objects.equals(namePortal, portal.namePortal);
    }

    public int hashCode() {
        return Objects.hash(super.hashCode(), namePortal);
    }

    @Override
    public String toString() {
        return "Portal{" +
                "namePortal='" + namePortal + '\'' +
                ", numeroPortal=" + numeroPortal +
                ", descPortal='" + descPortal + '\'' +
                ", irZona=" + irZona +
                ", aparecerPortal=" + aparecerPortal +
                '}';
    }
}
