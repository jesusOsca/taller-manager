package com.taller.repository;

import com.taller.model.Vehiculo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoRepository {

    /**
     * Guarda un vehículo nuevo en la base de datos
     */
    public void guardar(Vehiculo v) {
        String sql = "INSERT INTO vehiculos (patente, marca, modelo, anio, km_ultimo, nombre_duenio, telefono_duenio) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, v.getPatente());
            pstmt.setString(2, v.getMarca());
            pstmt.setString(3, v.getModelo());
            pstmt.setInt(4, v.getAnio());
            pstmt.setInt(5, v.getKmUltimo());
            pstmt.setString(6, v.getNombreDuenio());
            pstmt.setString(7, v.getTelefonoDuenio());

            pstmt.executeUpdate();
            System.out.println("✅ Vehículo guardado: " + v.getPatente());

        } catch (SQLException e) {
            System.err.println("❌ Error al guardar vehículo: " + e.getMessage());
        }
    }

    /**
     * Busca un vehículo específico por su patente (Exacto)
     */
    public Vehiculo buscarPorPatente(String patente) {
        String sql = "SELECT * FROM vehiculos WHERE patente = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, patente.toUpperCase());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearVehiculo(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * BÚSQUEDA DINÁMICA: Busca por patente, modelo o nombre del dueño.
     * Esto es lo que hace que el sistema se sienta "vivo".
     */
    public List<Vehiculo> buscarAvanzado(String filtro) {
        List<Vehiculo> resultados = new ArrayList<>();
        // El operador LIKE con % permite buscar coincidencias parciales
        String sql = "SELECT * FROM vehiculos WHERE patente LIKE ? OR modelo LIKE ? OR nombre_duenio LIKE ?";

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String query = "%" + filtro + "%";
            pstmt.setString(1, query);
            pstmt.setString(2, query);
            pstmt.setString(3, query);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                resultados.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultados;
    }

    /**
     * Método auxiliar para no repetir código al leer datos de la DB
     */
    private Vehiculo mapearVehiculo(ResultSet rs) throws SQLException {
        Vehiculo v = new Vehiculo();
        v.setId(rs.getInt("id"));
        v.setPatente(rs.getString("patente"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        v.setAnio(rs.getInt("anio"));
        v.setKmUltimo(rs.getInt("km_ultimo"));
        v.setNombreDuenio(rs.getString("nombre_duenio"));
        v.setTelefonoDuenio(rs.getString("telefono_duenio"));
        return v;
    }
}