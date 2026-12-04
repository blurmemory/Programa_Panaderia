package com.duoc.panaderia.dao;

import com.duoc.panaderia.model.Producto;

import java.util.List;

public interface ProductoDao {
    List<Producto> obtenerProductos() throws ProductoDaoException;
    Producto obtenerProductoPorId(Long id) throws ProductoDaoException;
    void crearProducto(Producto producto) throws ProductoDaoException;
    void actualizarProducto(Long id, Producto producto) throws ProductoDaoException;
    void eliminarProductoPorId(Long id) throws ProductoDaoException;
}
