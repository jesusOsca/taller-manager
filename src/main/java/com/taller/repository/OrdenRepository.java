package com.taller.repository;

import com.taller.model.OrdenTrabajo;
import java.sql.*;
import java.time.LocalDateTime;

public class OrdenRepository {

    public void guardar(OrdenTrabajo orden) {
        String sql = "INSERT INTO ordenes_trabajo (codigo, fecha_ingreso, estado, descripcion, vehiculo_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, orden.getCodigo());
            pstmt.setString(2, orden.getFechaIngreso().toString()); // Guardamos la fecha como texto ISO
            pstmt.setString(3, orden.getEstado());
            pstmt.setString(4, orden.getDescripcionProblema());
            pstmt.setInt(5, orden.getVehiculoId());

            pstmt.executeUpdate();
            System.out.println("✅ Orden guardada: " + orden.getCodigo());

        } catch (SQLException e) {
            System.err.println("❌ Error al guardar orden: " + e.getMessage());
        }
    }

    // Método para contar cuántas órdenes hay y generar el siguiente código correlativo
    public int obtenerSiguienteId() {
        String sql = "SELECT COUNT(*) FROM ordenes_trabajo";
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1) + 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 1;
    }
}