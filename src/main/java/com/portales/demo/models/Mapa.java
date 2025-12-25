package com.portales.demo.models;


import java.util.Objects;

public class Mapa {

    private String nombreZona;
    private int numeroZona;
    private String listPortales;

    public Mapa(String nombreZona, int numeroZona, String listPortales) {
        this.nombreZona = nombreZona;
        this.numeroZona = numeroZona;
        this.listPortales = listPortales;
    }

    public Mapa() {
    }


    public String getNombreZona() {
        return nombreZona;
    }

    public void setNombreZona(String nombreZona) {
        this.nombreZona = nombreZona;
    }

    public int getNumeroZona() {
        return numeroZona;
    }

    public void setNumeroZona(int numeroZona) {
        this.numeroZona = numeroZona;
    }

    public String getListPortales() {
        return listPortales;
    }

    public void setListPortales(String listPortales) {
        this.listPortales = listPortales;
    }

    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        if (!super.equals(object)) return false;
        Mapa mapa = (Mapa) object;
        return java.util.Objects.equals(nombreZona, mapa.nombreZona);
    }

    public int hashCode() {
        return Objects.hash(super.hashCode(), nombreZona);
    }

    @Override
    public String toString() {
        return "Mapa{" +
                "nombreZona='" + nombreZona + '\'' +
                ", numeroZona=" + numeroZona +
                ", listPortales='" + listPortales + '\'' +
                '}';
    }
}
