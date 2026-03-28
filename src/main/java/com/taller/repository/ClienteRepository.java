package com.taller.repository;

import com.taller.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ClienteRepository {

    public void guardar(Cliente cliente) {
        String sql = "INSERT INTO clientes (nombre, telefono, email) VALUES (?, ?, ?)";

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, cliente.getNombre());
            pstmt.setString(2, cliente.getTelefono());
            pstmt.setString(3, cliente.getEmail());
            pstmt.executeUpdate();

            System.out.println("✅ Cliente guardado en la tabla: " + cliente.getNombre());
        } catch (SQLException e) {
            System.err.println("❌ Error al guardar: " + e.getMessage());
        }
    }
}