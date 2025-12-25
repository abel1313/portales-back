package com.portales.demo.models;

public class Paso {
    public Estado anterior;
    public Portal portal;

    public Paso(Estado anterior, Portal portal) {
        this.anterior = anterior;
        this.portal = portal;
    }

}
