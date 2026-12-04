package com.duoc.panaderia.repository;

import com.duoc.panaderia.dao.ProductoDao;
import com.duoc.panaderia.dao.ProductoDaoException;
import com.duoc.panaderia.dao.ProductoDaoImpl;
import com.duoc.panaderia.model.Producto;

import java.util.List;

public class ProductoRepositoryImpl implements ProductoRepository {
    ProductoDao dao;

    public ProductoRepositoryImpl() {
        this.dao = new ProductoDaoImpl();
    }

    @Override
    public List<Producto> obtenerProductos() throws ProductoDaoException {
        return this.dao.obtenerProductos();
    }

    @Override
    public Producto obtenerProductoPorId(Long id) throws ProductoDaoException {
        return this.dao.obtenerProductoPorId(id);
    }

    @Override
    public void crearProducto(Producto producto) throws ProductoDaoException {
        this.dao.crearProducto(producto);
    }

    @Override
    public void actualizarProducto(Long id, Producto producto) throws ProductoDaoException {
        this.dao.actualizarProducto(id, producto);
    }

    @Override
    public void eliminarProductoPorId(Long id) throws ProductoDaoException {
        this.dao.eliminarProductoPorId(id);
    }
}
