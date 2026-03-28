package com.taller.service;

import com.taller.model.Cliente;
import com.taller.model.Vehiculo;
import com.taller.model.OrdenTrabajo;
import com.taller.repository.ClienteRepository;
import com.taller.repository.VehiculoRepository;
import com.taller.repository.OrdenRepository;
import java.time.LocalDateTime;

public class TallerService {

    private ClienteRepository clienteRepo = new ClienteRepository();
    private VehiculoRepository vehiculoRepo = new VehiculoRepository();
    private OrdenRepository ordenRepo = new OrdenRepository();

    /**
     * Busca un vehículo por su patente para autocompletar el formulario.
     */
    public Vehiculo buscarVehiculo(String patente) {
        return vehiculoRepo.buscarPorPatente(patente);
    }

    /**
     * MÉTODO MAESTRO: Genera la orden completa y registra cliente/auto si son nuevos.
     */
    public void generarOrdenCompleta(String nombre, String apellido, String celular,
                                     String patente, String modelo, int km, String servicio) {

        // 1. Buscamos si el vehículo ya existe
        Vehiculo v = vehiculoRepo.buscarPorPatente(patente);
        int vId;

        if (v == null) {
            // SI ES NUEVO: Creamos el registro del cliente base
            Cliente nuevoC = new Cliente(nombre + " " + apellido, celular, "");
            clienteRepo.guardar(nuevoC);

            // CREACIÓN DEL VEHÍCULO (Línea corregida con 6 parámetros)
            // patente, marca, modelo, año, nombreDueño, telefonoDueño
            v = new Vehiculo(patente.toUpperCase(), "GENÉRICA", modelo, 2026, nombre + " " + apellido, celular);
            vehiculoRepo.guardar(v);

            // Recuperamos el ID generado por la DB
            vId = vehiculoRepo.buscarPorPatente(patente).getId();
        } else {
            // SI YA EXISTE: Usamos el ID existente
            vId = v.getId();
        }

        // 2. CREAMOS LA ORDEN DE TRABAJO (Documento Histórico)
        OrdenTrabajo orden = new OrdenTrabajo();

        int proximoId = ordenRepo.obtenerSiguienteId();
        String codigoGenerado = "ORD-2026-" + String.format("%04d", proximoId);

        orden.setCodigo(codigoGenerado);
        orden.setVehiculoId(vId);
        orden.setEstado("EN_PROCESO");
        orden.setFechaIngreso(LocalDateTime.now());

        // Guardamos la "Foto del Momento" en la orden
        orden.setNombreCliente(nombre);
        orden.setApellidoCliente(apellido);
        orden.setCelularCliente(celular);
        orden.setModeloVehiculo(modelo);
        orden.setKilometraje(km);
        orden.setDescripcionProblema(servicio);

        // 3. PERSISTENCIA
        ordenRepo.guardar(orden);

        System.out.println("✅ Orden " + codigoGenerado + " procesada exitosamente.");
    }
}