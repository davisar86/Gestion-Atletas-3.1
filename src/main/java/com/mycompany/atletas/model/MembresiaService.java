/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.model;

import com.mycompany.atletas.util.Validador;

import java.util.List;

/**
 * Servicio para manejar la logica de membresias. - Solo puede existir UNA
 * membresia activa por atleta. - Se valida fecha. - Se permite cerrar
 * membresia.
 */
public class MembresiaService {

    private final MembresiaDAO membDAO;

    public MembresiaService() {
        this.membDAO = new MembresiaDAO();
    }

    // ===================================================
    // OBTENER MEMBRESIA ACTIVA
    // ===================================================
    public Membresia obtenerActiva(int idAtleta) {
        if (idAtleta <= 0) {
            return null;
        }
        return membDAO.obtenerMembresiaActiva(idAtleta);
    }

    // ===================================================
    // CREAR NUEVA MEMBRESIA (ahora acepta fechaFin opcional)
    // ===================================================
    public String crearMembresia(int idAtleta, String fechaInicio, String fechaFin) {

        if (idAtleta <= 0) {
            return "Atleta invalido.";
        }

        if (fechaInicio == null || fechaInicio.trim().isEmpty()) {
            return "Debe indicar la fecha de inicio.";
        }

        if (!Validador.esFechaValida(fechaInicio)) {
            return "La fecha de inicio no es valida (dd/MM/yyyy).";
        }

        if (fechaFin != null && !fechaFin.trim().isEmpty()) {
            if (!Validador.esFechaValida(fechaFin)) {
                return "La fecha de fin no es valida (dd/MM/yyyy).";
            }
            // comparar fechas
            try {
                java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                java.time.LocalDate ini = java.time.LocalDate.parse(fechaInicio.trim(), fmt);
                java.time.LocalDate fin = java.time.LocalDate.parse(fechaFin.trim(), fmt);
                if (fin.isBefore(ini)) {
                    return "La fecha fin no puede ser anterior a la fecha inicio.";
                }
            } catch (Exception e) {
                return "Error al procesar fechas.";
            }
        } else {
            fechaFin = null;
        }

        // ¿Ya tiene una activa?
        Membresia activa = membDAO.obtenerMembresiaActiva(idAtleta);
        if (activa != null) {
            return "El atleta ya tiene una membresia activa. Debe cerrarla antes de crear otra.";
        }

        // Crear objeto (fechaFin puede ser null)
        Membresia nueva = new Membresia(
                0, // id generado
                idAtleta,
                fechaInicio.trim(),
                fechaFin, // null si no hay fecha fin
                "Activa" // estado
        );

        boolean ok = membDAO.insertar(nueva);
        if (!ok) {
            return "No se pudo crear la membresia en la base de datos.";
        }

        return null; // sin errores
    }

    // ===================================================
    // CERRAR MEMBRESIA
    // ===================================================
    public String cerrarMembresia(int idMembresia, String fechaFin) {

        if (idMembresia <= 0) {
            return "ID de membresia invalido.";
        }

        if (fechaFin == null || fechaFin.trim().isEmpty()) {
            return "Debe indicar la fecha de cierre.";
        }

        if (!Validador.esFechaValida(fechaFin)) {
            return "La fecha de cierre no es valida (dd/MM/yyyy).";
        }

        Membresia m = membDAO.buscarPorId(idMembresia);
        if (m == null) {
            return "La membresia no existe.";
        }

        if (!m.getEstado().equalsIgnoreCase("Activa")) {
            return "La membresia ya esta cerrada.";
        }

        // Construir nueva membresia actualizada
        Membresia cerrada = new Membresia(
                m.getIdMembresia(),
                m.getIdAtleta(),
                m.getFechaInicio(),
                fechaFin.trim(),
                "Inactiva"
        );

        boolean ok = membDAO.actualizar(cerrada);
        if (!ok) {
            return "No se pudo cerrar la membresia en la base de datos.";
        }

        return null; // OK
    }

    // ===================================================
    // LISTAR TODAS (por si luego se necesita)
    // ===================================================
    public List<Membresia> listarTodas() {
        return membDAO.listarTodas();
    }
}
