package com.duoc.panaderia.repository;

import com.duoc.panaderia.dao.ProductoDaoException;
import com.duoc.panaderia.model.Producto;

import java.util.List;

public interface ProductoRepository {
    List<Producto> obtenerProductos() throws ProductoDaoException;
    Producto obtenerProductoPorId(Long id) throws ProductoDaoException;
    void crearProducto(Producto producto) throws ProductoDaoException;
    void actualizarProducto(Long id, Producto producto) throws ProductoDaoException;
    void eliminarProductoPorId(Long id) throws ProductoDaoException;
}
