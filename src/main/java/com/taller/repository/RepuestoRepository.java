package com.taller.repository;

import com.taller.model.Repuesto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepuestoRepository {

    public void guardar(Repuesto r) {
        String sql = "INSERT INTO repuestos (nombre, marca, stock, precio) VALUES (?, ?, ?, ?)";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, r.getNombre());
            pstmt.setString(2, r.getMarca());
            pstmt.setInt(3, r.getStock());
            pstmt.setDouble(4, r.getPrecio());
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<Repuesto> obtenerTodos() {
        List<Repuesto> lista = new ArrayList<>();
        String sql = "SELECT * FROM repuestos";
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Repuesto r = new Repuesto(rs.getString("nombre"), rs.getString("marca"),
                        rs.getInt("stock"), rs.getDouble("precio"));
                lista.add(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }
}