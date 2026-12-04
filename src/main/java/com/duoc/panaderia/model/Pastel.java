package com.duoc.panaderia.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Pastel extends Producto {
    public static final List<String> SABORES =
            Collections.unmodifiableList(Arrays.asList("Chocolate", "Vainilla", "Frutilla"));

    private Boolean llevaRelleno;
    private String sabor;

    public Pastel(Long id, Boolean vegano, String descripcion, Integer stock, Double precio,
                  Boolean llevaRelleno, String sabor) {
        super(id, vegano, descripcion, stock, precio);
        this.setLlevaRelleno(llevaRelleno);
        this.setSabor(sabor);
    }

    @Override
    public String toString() {
        return "Pastel{" +
                "llevaRelleno=" + llevaRelleno +
                ", sabor='" + sabor + '\'' +
                '}' + super.toString();
    }

    public Boolean isLlevaRelleno() {
        return llevaRelleno;
    }

    public void setLlevaRelleno(Boolean llevaRelleno) {
        if (llevaRelleno == null) {
            throw new IllegalArgumentException("Debe indicar si el pastel lleva relleno.");
        }
        this.llevaRelleno = llevaRelleno;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        if (sabor == null || !SABORES.contains(sabor)) {
            throw new IllegalArgumentException("Sabor invalido. Opciones: " + SABORES);
        }
        this.sabor = sabor;
    }
}
