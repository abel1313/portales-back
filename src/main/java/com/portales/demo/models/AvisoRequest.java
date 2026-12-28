package com.portales.demo.models;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class AvisoRequest {
    private String mapa;
    private int zona;
    // Cuentas destino explicitas (nunca se reenvia a todas por defecto).
    private List<String> cuentaIds;
}
