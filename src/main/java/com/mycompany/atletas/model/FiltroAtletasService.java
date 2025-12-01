/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio de filtros para atletas.
 *
 * - Lee SIEMPRE desde la base de datos mediante AtletaDAO (persistencia real).
 * - Permite combinar varios criterios opcionales:
 *      nombreOCedula  -> búsqueda parcial (contains, case-insensitive)
 *      idCategoria    -> id exacto de categoría (si es null o <=0 se ignora)
 *      idEntrenador   -> id exacto de entrenador (si es null o <=0 se ignora)
 *      estado         -> "Activo" / "Inactivo" (case-insensitive, null = ignora)
 *      esFederado     -> "Si" / "No"          (case-insensitive, null = ignora)
 *
 * Esta clase es totalmente reutilizable para consola y para la futura GUI.
 */

public class FiltroAtletasService {

    private final AtletaDAO atletaDAO;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public FiltroAtletasService() {
        this.atletaDAO = new AtletaDAO();
    }

    /**
     * Filtros combinados sobre atletas (persistencia real en BD).
     *
     * @param nombreOCedula   texto parcial (nombre o cédula)
     * @param idCategoria     categoría (null o <= 0 ignora)
     * @param idEntrenador    entrenador (null o <= 0 ignora)
     * @param estado          Activo / Inactivo
     * @param esFederado      Si / No
     * @param sexo            M / F
     * @param fechaDesde      dd/MM/yyyy (null = ignora)
     * @param fechaHasta      dd/MM/yyyy (null = ignora)
     */
    public List<Atleta> filtrarAtletas(
            String nombreOCedula,
            Integer idCategoria,
            Integer idEntrenador,
            String estado,
            String esFederado,
            String sexo,
            String fechaDesde,
            String fechaHasta) {

        // 1) Cargar datos REALES desde BD (persistencia)
        List<Atleta> todos = atletaDAO.listarTodos();
        if (todos == null || todos.isEmpty()) {
            return Collections.emptyList();
        }

        // 2) Normalizar
        String patron = normalizar(nombreOCedula);
        String estadoFiltro = normalizar(estado);
        String federadoFiltro = normalizar(esFederado);
        String sexoFiltro = normalizar(sexo);

        LocalDate fDesde = parseFecha(fechaDesde);
        LocalDate fHasta = parseFecha(fechaHasta);

        // 3) Aplicar todos los filtros encadenados
        return todos.stream()
                .filter(a -> coincideNombreOCedula(a, patron))
                .filter(a -> coincideCategoria(a, idCategoria))
                .filter(a -> coincideEntrenador(a, idEntrenador))
                .filter(a -> coincideEstado(a, estadoFiltro))
                .filter(a -> coincideFederado(a, federadoFiltro))
                .filter(a -> coincideSexo(a, sexoFiltro))
                .filter(a -> coincideFechaIngreso(a, fDesde, fHasta))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // ======================================================
    // Helpers internos
    // ======================================================

    private String normalizar(String valor) {
        if (valor == null) return null;
        String v = valor.trim();
        return v.isEmpty() ? null : v.toLowerCase();
    }

    private LocalDate parseFecha(String txt) {
        if (txt == null || txt.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(txt.trim(), FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private boolean coincideNombreOCedula(Atleta a, String patron) {
        if (patron == null) return true;
        return a.getNombre().toLowerCase().contains(patron)
                || a.getCedula().toLowerCase().contains(patron);
    }

    private boolean coincideCategoria(Atleta a, Integer idCategoria) {
        return (idCategoria == null || idCategoria <= 0) || a.getIdCategoria() == idCategoria;
    }

    private boolean coincideEntrenador(Atleta a, Integer idEntrenador) {
        return (idEntrenador == null || idEntrenador <= 0) || a.getIdEntrenador() == idEntrenador;
    }

    private boolean coincideEstado(Atleta a, String estadoFiltro) {
        if (estadoFiltro == null) return true;
        return a.getEstado().equalsIgnoreCase(estadoFiltro);
    }

    private boolean coincideFederado(Atleta a, String federadoFiltro) {
        if (federadoFiltro == null) return true;
        return a.getEsFederado().equalsIgnoreCase(federadoFiltro);
    }

    private boolean coincideSexo(Atleta a, String sexoFiltro) {
        if (sexoFiltro == null) return true;
        return a.getSexo().equalsIgnoreCase(sexoFiltro);
    }

    private boolean coincideFechaIngreso(Atleta a, LocalDate desde, LocalDate hasta) {
        LocalDate ingreso = parseFecha(a.getFechaIngresoAsociacion());
        if (ingreso == null) return false;

        if (desde != null && ingreso.isBefore(desde)) return false;
        if (hasta != null && ingreso.isAfter(hasta)) return false;

        return true;
    }
}