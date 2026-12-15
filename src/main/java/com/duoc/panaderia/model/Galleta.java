package com.duoc.panaderia.model;

import java.util.List;

public class Galleta extends Producto {
    public static final List<String> TIPOS_GALLETA =
            List.of("Avena", "Chocolate", "Mantequilla");

    private String tipoGalleta;
    private Boolean sinAzucar;
    private Integer unidadesPorPaquete;
    private Double pesoGramos;

    public Galleta(Long id, Boolean vegano, String descripcion, Integer stock, Double precio,
                   String tipoGalleta, Boolean sinAzucar, Integer unidadesPorPaquete, Double pesoGramos) {
        super(id, vegano, descripcion, stock, precio);
        this.setTipoGalleta(tipoGalleta);
        this.setSinAzucar(sinAzucar);
        this.setUnidadesPorPaquete(unidadesPorPaquete);
        this.setPesoGramos(pesoGramos);
    }

    public String getTipoGalleta() {
        return tipoGalleta;
    }

    public void setTipoGalleta(String tipoGalleta) {
        if (tipoGalleta == null || !TIPOS_GALLETA.contains(tipoGalleta)) {
            throw new IllegalArgumentException("Tipo de galleta inválido. Opciones: " + TIPOS_GALLETA);
        }
        this.tipoGalleta = tipoGalleta;
    }

    public Boolean getSinAzucar() {
        return sinAzucar;
    }

    public void setSinAzucar(Boolean sinAzucar) {
        if (sinAzucar == null) {
            throw new IllegalArgumentException("Debe indicar si la galleta es sin azúcar.");
        }
        this.sinAzucar = sinAzucar;
    }

    public Integer getUnidadesPorPaquete() {
        return unidadesPorPaquete;
    }

    public void setUnidadesPorPaquete(Integer unidadesPorPaquete) {
        if (unidadesPorPaquete == null || unidadesPorPaquete < 1 || unidadesPorPaquete > 100) {
            throw new IllegalArgumentException("Las unidades por paquete deben estar entre 1 y 100.");
        }
        this.unidadesPorPaquete = unidadesPorPaquete;
    }

    public Double getPesoGramos() {
        return pesoGramos;
    }

    public void setPesoGramos(Double pesoGramos) {
        if (pesoGramos == null || !Double.isFinite(pesoGramos) || pesoGramos <= 0 || pesoGramos > 5000) {
            throw new IllegalArgumentException("El peso debe ser mayor que 0 y no superar 5000 gramos.");
        }
        this.pesoGramos = pesoGramos;
    }

    @Override
    public String toString() {
        return "Galleta{" +
                "tipoGalleta='" + tipoGalleta + '\'' +
                ", sinAzucar=" + sinAzucar +
                ", unidadesPorPaquete=" + unidadesPorPaquete +
                ", pesoGramos=" + pesoGramos +
                '}' + super.toString();
    }
}
