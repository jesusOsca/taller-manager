package com.taller.model;

/**
 * Clase Modelo para Vehículos.
 * Representa la unidad que ingresa al taller y su vinculación con el dueño.
 */
public class Vehiculo {
    private int id;
    private String patente;
    private String marca;
    private String modelo;
    private int anio;
    private int kmUltimo; // Kilometraje registrado en la última visita

    // Datos del Dueño (Para búsqueda rápida y visualización en listas)
    private String nombreDuenio;
    private String telefonoDuenio;

    // Constructor vacío (Necesario para que las librerías de DB y Tablas funcionen)
    public Vehiculo() {}

    // Constructor completo para creación rápida
    public Vehiculo(String patente, String marca, String modelo, int anio, String nombreDuenio, String telefonoDuenio) {
        this.patente = patente;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.nombreDuenio = nombreDuenio;
        this.telefonoDuenio = telefonoDuenio;
    }

    // --- GETTERS Y SETTERS ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPatente() { return patente; }
    public void setPatente(String patente) { this.patente = patente != null ? patente.toUpperCase() : null; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }

    public int getKmUltimo() { return kmUltimo; }
    public void setKmUltimo(int kmUltimo) { this.kmUltimo = kmUltimo; }

    public String getNombreDuenio() { return nombreDuenio; }
    public void setNombreDuenio(String nombreDuenio) { this.nombreDuenio = nombreDuenio; }

    public String getTelefonoDuenio() { return telefonoDuenio; }
    public void setTelefonoDuenio(String telefonoDuenio) { this.telefonoDuenio = telefonoDuenio; }

    // Método útil para mostrar el vehículo en combos o listas desplegables
    @Override
    public String toString() {
        return patente + " - " + marca + " " + modelo + " (" + nombreDuenio + ")";
    }
}