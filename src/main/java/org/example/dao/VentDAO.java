package org.example.dao;

import org.example.Conexion;
import org.example.model.DetalleVenta;
import org.example.model.Venta;

import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class VentDAO {

    // CAMBIO: Ahora devuelve int (el ID generado) en vez de boolean
    public int registrarVenta(Venta venta) {
        Connection con = Conexion.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        int idVentaGenerado = -1; // -1 significa error por defecto

        try {
            con.setAutoCommit(false);

            // 1. Insertar Venta
            String sqlVenta = "INSERT INTO ventas (total, id_usuario) VALUES (?, ?)";
            ps = con.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
            ps.setDouble(1, venta.getTotal());
            ps.setInt(2, venta.getIdUsuario());
            ps.executeUpdate();

            // 2. CAPTURAR EL ID (La parte importante)
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                idVentaGenerado = rs.getInt(1); // Aquí atrapamos el ID (ej: 50)
            }

            // 3. Insertar Detalles usando ese ID
            String sqlDetalle = "INSERT INTO detalle_ventas (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";
            String sqlUpdateStock = "UPDATE productos SET stock_actual = stock_actual - ? WHERE id_producto = ?";

            PreparedStatement psDetalle = con.prepareStatement(sqlDetalle);
            PreparedStatement psStock = con.prepareStatement(sqlUpdateStock);

            for (DetalleVenta dv : venta.getDetalles()) {
                // Detalle
                psDetalle.setInt(1, idVentaGenerado); // Usamos el ID recién creado
                psDetalle.setInt(2, dv.getIdProducto());
                psDetalle.setInt(3, dv.getCantidad());
                psDetalle.setDouble(4, dv.getPrecioUnitario());
                psDetalle.setDouble(5, dv.getSubtotal());
                psDetalle.executeUpdate();

                // Stock
                psStock.setInt(1, dv.getCantidad());
                psStock.setInt(2, dv.getIdProducto());
                int stockCheck = psStock.executeUpdate();

                if (stockCheck == 0) {
                    throw new SQLException("Error de stock en producto ID: " + dv.getIdProducto());
                }
            }

            con.commit();
            System.out.println(" Venta registrada con ID: " + idVentaGenerado);

        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
            idVentaGenerado = -1; // Marcamos error
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) { ex.printStackTrace(); }
        } finally {
            // ... (Tu código de cerrar conexiones va aquí igual que antes) ...
        }

        return idVentaGenerado; // Devolvemos el número (ej: 50) o -1 si falló
    }

    public List<Venta> listarVentas() {
        List<Venta> lista = new ArrayList<>();

        // Consulta con JOIN para obtener el nombre del cajero
        String sql = "SELECT v.id_venta, v.fecha_venta, v.total, u.nombre as nombre_cajero " +
                "FROM ventas v " +
                "INNER JOIN usuarios u ON v.id_usuario = u.id_usuario " +
                "ORDER BY v.fecha_venta DESC";

        // 1. EL BLOQUE TRY (El salvavidas)
        // Todo lo que está entre paréntesis () se cierra automáticamente
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql); // <--- Esto lanza SQLException
             ResultSet rs = ps.executeQuery()) {               // <--- Esto también

            while (rs.next()) {
                Venta v = new Venta();
                v.setId(rs.getInt("id_venta"));
                v.setFecha(rs.getString("fecha_venta"));
                v.setTotal(rs.getDouble("total"));
                v.setNombreUsuario(rs.getString("nombre_cajero"));
                lista.add(v);
            }

        } catch (SQLException e) {
            // 2. EL CATCH (Qué hacer si falla)
            // Aquí capturamos la "SQLException" que te daba error
            System.err.println("Error al listar ventas: " + e.getMessage());
        }

        return lista;
    }

    public List<Venta> listarVentasConFiltros(String periodo, int idUsuario) {
        List<Venta> lista = new ArrayList<>();

        // 1. SQL Base: Truco "WHERE 1=1" para poder agregar "AND..." sin miedo
        String sql = "SELECT v.id_venta, v.fecha_venta, v.total, u.nombre as nombre_cajero " +
                "FROM ventas v " +
                "INNER JOIN usuarios u ON v.id_usuario = u.id_usuario " +
                "WHERE 1=1 ";

        // 2. Filtro de Tiempo (SQL Dinámico)
        if (periodo.equals("Hoy")) {
            sql += " AND DATE(v.fecha_venta) = CURDATE() ";
        } else if (periodo.equals("Esta Semana")) {
            sql += " AND YEARWEEK(v.fecha_venta, 1) = YEARWEEK(CURDATE(), 1) ";
        } else if (periodo.equals("Este Mes")) {
            sql += " AND MONTH(v.fecha_venta) = MONTH(CURDATE()) AND YEAR(v.fecha_venta) = YEAR(CURDATE()) ";
        }
        // Si es "Todos", no agregamos nada

        // 3. Filtro de Usuario
        if (idUsuario > 0) {
            sql += " AND v.id_usuario = ? ";
        }

        sql += " ORDER BY v.fecha_venta DESC";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Asignar el parámetro de usuario si es necesario
            if (idUsuario > 0) {
                ps.setInt(1, idUsuario);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Venta v = new Venta();
                    v.setId(rs.getInt("id_venta"));
                    v.setFecha(rs.getString("fecha_venta"));
                    v.setTotal(rs.getDouble("total"));
                    v.setNombreUsuario(rs.getString("nombre_cajero"));
                    lista.add(v);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al filtrar ventas: " + e.getMessage());
        }
        return lista;
    }
}