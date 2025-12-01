package com.mycompany.atletas.model;

import java.util.List;

public class TorneoService {

    private final TorneoDAO dao;

    public TorneoService() {
        this.dao = new TorneoDAO();
    }

    public String crearTorneo(String nombre, String anioTexto, boolean esNacional) {
        // Validaciones
        if (nombre == null || nombre.trim().isEmpty()) {
            return "El nombre del torneo es obligatorio.";
        }
        
        int anio;
        try {
            anio = Integer.parseInt(anioTexto);
            if (anio < 1900 || anio > 2100) return "El año no es válido.";
        } catch (NumberFormatException e) {
            return "El año debe ser un número entero.";
        }

        Torneo t = new Torneo();
        t.setNombreTorneo(nombre.trim());
        t.setAnio(anio);
        t.setEsNacional(esNacional ? "Si" : "No");

        // Llamada al DAO (Necesitamos asegurarnos que TorneoDAO tenga este metodo)
        if (dao.insertar(t)) {
            return null; // Todo OK
        } else {
            return "Error al guardar en la base de datos.";
        }
    }
    
    public String actualizarTorneo(Torneo t, String nombre, String anioTexto, boolean esNacional) {
        if (nombre == null || nombre.trim().isEmpty()) return "Nombre obligatorio.";
        
        int anio;
        try {
            anio = Integer.parseInt(anioTexto);
        } catch (NumberFormatException e) { return "Año inválido."; }
        
        t.setNombreTorneo(nombre.trim());
        t.setAnio(anio);
        t.setEsNacional(esNacional ? "Si" : "No");
        
        if (dao.actualizar(t)) return null;
        return "Error al actualizar.";
    }

    public List<Torneo> listarTodos() {
        return dao.listarTodos();
    }
    
    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }
    
    public Torneo buscarPorId(int id) {
        return dao.buscarPorId(id);
    }
}