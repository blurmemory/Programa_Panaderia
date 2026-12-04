package com.duoc.panaderia.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Pan extends Producto {
    public static final List<String> TIPOS_PAN =
            Collections.unmodifiableList(Arrays.asList("Marraqueta", "Hallulla", "Molde"));

    private Boolean esIntegral;
    private String tipoPan;

    public Pan(Long id, Boolean vegano, String descripcion, Integer stock, Double precio,
               Boolean esIntegral, String tipoPan) {
        super(id, vegano, descripcion, stock, precio);
        this.setEsIntegral(esIntegral);
        this.setTipoPan(tipoPan);
    }

    @Override
    public String toString() {
        return "Pan{" +
                "esIntegral=" + esIntegral +
                ", tipoPan='" + tipoPan + '\'' +
                '}' + super.toString();
    }

    public Boolean isEsIntegral() {
        return esIntegral;
    }

    public void setEsIntegral(Boolean esIntegral) {
        if (esIntegral == null) {
            throw new IllegalArgumentException("Debe indicar si el pan es integral.");
        }
        this.esIntegral = esIntegral;
    }

    public String getTipoPan() {
        return tipoPan;
    }

    public void setTipoPan(String tipoPan) {
        if (tipoPan == null || !TIPOS_PAN.contains(tipoPan)) {
            throw new IllegalArgumentException("Tipo de pan invalido. Opciones: " + TIPOS_PAN);
        }
        this.tipoPan = tipoPan;
    }
}
