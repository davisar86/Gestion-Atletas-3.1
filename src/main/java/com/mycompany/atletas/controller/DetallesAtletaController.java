package com.mycompany.atletas.controller;

import com.mycompany.atletas.model.*;
import java.util.List;

/**
 * Controlador especializado en la información "detalle" del atleta:
 * - Medidas Físicas
 * - Posiciones de Juego
 * - Historial de Torneos
 */
public class DetallesAtletaController {

    private final MedidaFisicaDAO medidaDAO;
    private final PosicionDAO posicionDAO;
    private final TorneoDAO torneoDAO;

    public DetallesAtletaController() {
        this.medidaDAO = new MedidaFisicaDAO();
        this.posicionDAO = new PosicionDAO();
        this.torneoDAO = new TorneoDAO();
    }

    // ========================================================
    // GESTIÓN DE MEDIDAS FÍSICAS
    // ========================================================
    
    /**
     * Guarda un nuevo registro de medidas físicas.
     * @param medida Objeto con los datos.
     * @return true si se guardó correctamente.
     */
    public boolean guardarNuevaMedida(MedidaFisica medida) {
        // Validaciones básicas de negocio
        if (medida.getEstaturaCm() <= 0 || medida.getPesoKg() <= 0) {
            return false; // Datos inválidos, no se puede tener peso o altura 0 o negativa
        }
        // Podrías agregar más validaciones aquí (ej. fecha no futura)
        
        return medidaDAO.insertar(medida);
    }

    /**
     * Obtiene todo el historial de medidas de un atleta.
     * @param idAtleta ID del atleta.
     * @return Lista de medidas.
     */
    public List<MedidaFisica> obtenerHistorialMedidas(int idAtleta) {
        return medidaDAO.listarPorAtleta(idAtleta);
    }

    // ========================================================
    // GESTIÓN DE POSICIONES DE JUEGO
    // ========================================================

    /**
     * Obtiene la lista de todas las posiciones posibles (Catálogo).
     * Ej: Central, Líbero, Punta, etc.
     */
    public List<Posicion> obtenerCatalogoPosiciones() {
        return posicionDAO.listarTodas();
    }

    /**
     * Obtiene las posiciones que JUEGA un atleta específico.
     */
    public List<Posicion> obtenerPosicionesDeAtleta(int idAtleta) {
        return posicionDAO.listarPorAtleta(idAtleta);
    }

    /**
     * Asigna una nueva posición a un atleta.
     */
    public boolean agregarPosicion(int idAtleta, int idPosicion) {
        return posicionDAO.asignarPosicion(idAtleta, idPosicion);
    }
    
    /**
     * Quita una posición asignada a un atleta.
     */
    public boolean quitarPosicion(int idAtleta, int idPosicion) {
        return posicionDAO.eliminarPosicionAtleta(idAtleta, idPosicion);
    }

    // ========================================================
    // GESTIÓN DE TORNEOS
    // ========================================================

    /**
     * Obtiene la lista de todos los torneos registrados en el sistema.
     */
    public List<Torneo> obtenerCatalogoTorneos() {
        return torneoDAO.listarTodos();
    }

    /**
     * Obtiene el historial de torneos en los que ha participado un atleta.
     */
    public List<Torneo> obtenerTorneosDeAtleta(int idAtleta) {
        return torneoDAO.listarPorAtleta(idAtleta);
    }

    /**
     * Inscribe a un atleta en un torneo.
     */
    public boolean inscribirEnTorneo(int idAtleta, int idTorneo) {
        return torneoDAO.agregarParticipacion(idAtleta, idTorneo);
    }
    
    /**
     * Retira la inscripción de un atleta en un torneo.
     */
    public boolean retirarDeTorneo(int idAtleta, int idTorneo) {
        return torneoDAO.eliminarParticipacion(idAtleta, idTorneo);
    }
}