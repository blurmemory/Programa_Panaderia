package com.duoc.panaderia.dao;

import com.duoc.panaderia.database.ConexionDB;
import com.duoc.panaderia.model.Galleta;
import com.duoc.panaderia.model.Pan;
import com.duoc.panaderia.model.Pastel;
import com.duoc.panaderia.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductoDaoImpl implements ProductoDao {

    private static final String LISTAR = "SELECT "
            + "id, descripcion, vegano, stock, precio, esIntegral, tipoPan, llevaRelleno, sabor, "
            + "tipoGalleta, sinAzucar, unidadesPorPaquete, pesoGramos, categoria "
            + "FROM productos ORDER BY id";

    private static final String CREAR = "INSERT INTO productos " +
            "(descripcion, vegano, stock, precio, esIntegral, tipoPan, llevaRelleno, sabor, " +
            "tipoGalleta, sinAzucar, unidadesPorPaquete, pesoGramos, categoria) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String ACTUALIZAR = "UPDATE productos SET " +
            "descripcion = ?, vegano = ?, stock = ?, precio = ?, esIntegral = ?, tipoPan = ?, " +
            "llevaRelleno = ?, sabor = ?, tipoGalleta = ?, sinAzucar = ?, " +
            "unidadesPorPaquete = ?, pesoGramos = ?, categoria = ? " +
            "WHERE id = ?";

    private static final String ELIMINAR = "DELETE FROM productos WHERE id = ?";

    private static final String BUSCAR_POR_ID = "SELECT "
            + "id, descripcion, vegano, stock, precio, esIntegral, tipoPan, llevaRelleno, sabor, "
            + "tipoGalleta, sinAzucar, unidadesPorPaquete, pesoGramos, categoria "
            + "FROM productos WHERE id = ?";

    @Override
    public List<Producto> obtenerProductos() throws ProductoDaoException {
        List<Producto> listadoDeProductos = new ArrayList<>();
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                listadoDeProductos.add(mapearProducto(rs));
            }
        } catch (SQLException ex) {
            System.out.println("Error SQL:" + ex.getMessage());
            throw traducirErrorSql(ex);
        }
        return listadoDeProductos;
    }

    @Override
    public Producto obtenerProductoPorId(Long id) throws ProductoDaoException {
        validarId(id);
        Producto p = null;
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(BUSCAR_POR_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    p = mapearProducto(rs);
                }
            }
        } catch (SQLException ex) {
            System.out.println("Error SQL:" + ex.getMessage());
            throw traducirErrorSql(ex);
        }
        return p;
    }

    @Override
    public void crearProducto(Producto producto) throws ProductoDaoException {
        if (producto == null) {
            throw new ProductoDaoException("El producto es obligatorio.");
        }
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(CREAR, new String[]{"ID"})) {
            asignarParametros(ps, producto);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    producto.setId(keys.getLong(1));
                }
            }
        } catch (SQLException ex) {
            System.out.println("Error SQL:" + ex.getMessage());
            throw traducirErrorSql(ex);
        }
    }

    @Override
    public void actualizarProducto(Long id, Producto producto) throws ProductoDaoException {
        validarId(id);
        if (producto == null) {
            throw new ProductoDaoException("El producto es obligatorio.");
        }
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(ACTUALIZAR)) {
            asignarParametros(ps, producto);
            ps.setLong(14, id);
            if (ps.executeUpdate() == 0) {
                throw new ProductoDaoException("No existe un producto con ID " + id + ".");
            }
        } catch (SQLException ex) {
            System.out.println("Error SQL:" + ex.getMessage());
            throw traducirErrorSql(ex);
        }
    }

    @Override
    public void eliminarProductoPorId(Long id) throws ProductoDaoException {
        validarId(id);
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(ELIMINAR)) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) {
                throw new ProductoDaoException("No existe un producto con ID " + id + ".");
            }
        } catch (SQLException ex) {
            System.out.println("Error SQL:" + ex.getMessage());
            throw traducirErrorSql(ex);
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new ProductoDaoException("El ID debe ser un número positivo.");
        }
    }

    private ProductoDaoException traducirErrorSql(SQLException ex) {
        String mensaje = ex.getMessage() == null ? "" : ex.getMessage().toUpperCase();
        boolean faltaColumnaGalleta = ex.getErrorCode() == 904
                && (mensaje.contains("TIPOGALLETA") || mensaje.contains("SINAZUCAR")
                || mensaje.contains("UNIDADESPORPAQUETE") || mensaje.contains("PESOGRAMOS"));

        if (faltaColumnaGalleta) {
            return new ProductoDaoException(
                    "La tabla PRODUCTOS aún no tiene las columnas de Galleta. "
                            + "Conéctate como PANADERIA a FREEPDB1 y ejecuta "
                            + "sql/migracion_galleta.sql; después vuelve a abrir la aplicación.", ex);
        }
        return new ProductoDaoException("Error SQL:" + ex.getMessage(), ex);
    }

    // Escritura polimórfica: instanceof decide los campos específicos y la categoría.
    private void asignarParametros(PreparedStatement ps, Producto producto) throws SQLException {
        ps.setString(1, producto.getDescripcion());
        ps.setInt(2, producto.getVegano() ? 1 : 0);
        ps.setInt(3, producto.getStock());
        ps.setDouble(4, producto.getPrecio());

        if (producto instanceof Pan) {
            Pan p = (Pan) producto;
            ps.setInt(5, p.isEsIntegral() ? 1 : 0);
            ps.setString(6, p.getTipoPan());
            ps.setInt(7, 0);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.NUMERIC);
            ps.setNull(11, Types.NUMERIC);
            ps.setNull(12, Types.DOUBLE);
            ps.setString(13, "pan");
        } else if (producto instanceof Pastel) {
            Pastel p = (Pastel) producto;
            ps.setInt(5, 0);
            ps.setNull(6, Types.VARCHAR);
            ps.setInt(7, p.isLlevaRelleno() ? 1 : 0);
            ps.setString(8, p.getSabor());
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.NUMERIC);
            ps.setNull(11, Types.NUMERIC);
            ps.setNull(12, Types.DOUBLE);
            ps.setString(13, "pastel");
        } else if (producto instanceof Galleta) {
            Galleta g = (Galleta) producto;
            ps.setInt(5, 0);
            ps.setNull(6, Types.VARCHAR);
            ps.setInt(7, 0);
            ps.setNull(8, Types.VARCHAR);
            ps.setString(9, g.getTipoGalleta());
            ps.setInt(10, g.getSinAzucar() ? 1 : 0);
            ps.setInt(11, g.getUnidadesPorPaquete());
            ps.setDouble(12, g.getPesoGramos());
            ps.setString(13, "galleta");
        } else {
            throw new ProductoDaoException("Tipo de producto no soportado.");
        }
    }

    // Lectura polimorfica: la columna categoria decide la subclase a instanciar
    private Producto mapearProducto(ResultSet rs) throws SQLException {
        String categoria = rs.getString("categoria");
        long id = rs.getLong("id");
        String descripcion = rs.getString("descripcion");
        boolean vegano = rs.getInt("vegano") == 1;
        int stock = rs.getInt("stock");
        double precio = rs.getDouble("precio");
        boolean esIntegral = rs.getInt("esIntegral") == 1;
        String tipoPan = rs.getString("tipoPan");
        boolean llevaRelleno = rs.getInt("llevaRelleno") == 1;
        String sabor = rs.getString("sabor");
        String tipoGalleta = rs.getString("tipoGalleta");
        boolean sinAzucar = rs.getInt("sinAzucar") == 1;
        int unidadesPorPaquete = rs.getInt("unidadesPorPaquete");
        double pesoGramos = rs.getDouble("pesoGramos");

        try {
            if ("pan".equals(categoria)) {
                return new Pan(id, vegano, descripcion, stock, precio, esIntegral, tipoPan);
            } else if ("pastel".equals(categoria)) {
                return new Pastel(id, vegano, descripcion, stock, precio, llevaRelleno, sabor);
            } else if ("galleta".equals(categoria)) {
                return new Galleta(id, vegano, descripcion, stock, precio,
                        tipoGalleta, sinAzucar, unidadesPorPaquete, pesoGramos);
            }
        } catch (IllegalArgumentException ex) {
            throw new ProductoDaoException("Datos inconsistentes en BD (id " + id + "): " + ex.getMessage(), ex);
        }
        throw new ProductoDaoException("Categoría desconocida en BD (id " + id + "): " + categoria);
    }

    /* Solo para test */
    public static void main(String[] args) {
        ProductoDao dao = new ProductoDaoImpl();
        List<Producto> listado = dao.obtenerProductos();

        for (Producto p : listado) {
            System.out.println(p.toString());
        }
    }
}
