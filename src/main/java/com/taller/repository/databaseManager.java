package com.taller.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class databaseManager {
    private static final String URL = "jdbc:sqlite:taller.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void inicializarDB() {
        // 1. Tabla de Repuestos y Accesorios (Stock)
        String sqlRepuestos = "CREATE TABLE IF NOT EXISTS repuestos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nombre TEXT NOT NULL," +
                "marca TEXT," +
                "stock INTEGER DEFAULT 0," +
                "precio REAL" +
                ");";

        // 2. Tabla de Vehículos (Base de datos de la flota)
        String sqlVehiculos = "CREATE TABLE IF NOT EXISTS vehiculos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "patente TEXT UNIQUE NOT NULL," +
                "marca TEXT, modelo TEXT, anio INTEGER, km_ultimo INTEGER" +
                ");";

        // 3. Tabla de Órdenes de Trabajo (Documento Principal)
        String sqlOrdenes = "CREATE TABLE IF NOT EXISTS ordenes_trabajo (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "codigo TEXT UNIQUE," +
                "fecha_ingreso DATETIME," +
                "cliente_nombre TEXT, cliente_dni TEXT, cliente_tel TEXT, cliente_email TEXT," +
                "patente TEXT, marca TEXT, modelo TEXT, km_ingreso INTEGER," +
                "servicio_solicitado TEXT," + // Lo que dice el cliente
                "diagnostico_tecnico TEXT," + // Lo que ve el mecánico
                "presupuesto_estimado REAL," +
                "pago_confirmado INTEGER DEFAULT 0," + // 0: Pendiente, 1: Pagado
                "estado TEXT" + // ABIERTA, EN PROCESO, FINALIZADA
                ");";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlRepuestos);
            stmt.execute(sqlVehiculos);
            stmt.execute(sqlOrdenes);
            System.out.println("✅ Estructura DMS Profesional Inicializada.");
        } catch (SQLException e) {
            System.err.println("❌ Error en DB: " + e.getMessage());
        }
    }
}