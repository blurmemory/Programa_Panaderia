package com.duoc.panaderia.model;

public abstract class Producto {
    private Long id;
    private Boolean vegano;
    private String descripcion;
    private Integer stock;
    private Double precio;

    public Producto(Long id, Boolean vegano, String descripcion, Integer stock, Double precio) {
        this.setId(id);
        this.setVegano(vegano);
        this.setDescripcion(descripcion);
        this.setStock(stock);
        this.setPrecio(precio);
    }

    @Override
    public String toString() {
        return "Producto{" +
                "id=" + id +
                ", vegano=" + vegano +
                ", descripcion='" + descripcion + '\'' +
                ", stock=" + stock +
                ", precio=" + precio +
                '}';
    }

    public Long getId() {
        return id;
    }

    // El id es null mientras el producto no se ha persistido
    public void setId(Long id) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("El ID debe ser un numero positivo.");
        }
        this.id = id;
    }

    public Boolean getVegano() {
        return vegano;
    }

    public void setVegano(Boolean vegano) {
        if (vegano == null) {
            throw new IllegalArgumentException("Debe indicar si el producto es vegano.");
        }
        this.vegano = vegano;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripcion no puede estar vacia.");
        }
        if (descripcion.trim().length() > 100) {
            throw new IllegalArgumentException("La descripcion no puede superar los 100 caracteres.");
        }
        this.descripcion = descripcion.trim();
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        if (stock == null) {
            throw new IllegalArgumentException("El stock es obligatorio.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        if (stock > 999999) {
            throw new IllegalArgumentException("El stock no puede superar 999999.");
        }
        this.stock = stock;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        if (precio == null || precio.isNaN() || precio.isInfinite()) {
            throw new IllegalArgumentException("El precio es obligatorio y debe ser un numero valido.");
        }
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que 0.");
        }
        this.precio = precio;
    }
}
