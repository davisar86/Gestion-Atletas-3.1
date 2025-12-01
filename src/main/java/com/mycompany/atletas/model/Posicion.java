package com.mycompany.atletas.model;

/**
 * Representa una posición de juego en Voleibol.
 * Mapea la tabla 'posiciones'.
 */
public class Posicion {

    private int idPosicion;
    private String nombrePosicion;

    public Posicion() {
    }

    public Posicion(int idPosicion, String nombrePosicion) {
        this.idPosicion = idPosicion;
        this.nombrePosicion = nombrePosicion;
    }

    // --- Getters ---
    public int getIdPosicion() { return idPosicion; }
    public String getNombrePosicion() { return nombrePosicion; }

    // --- Setters ---
    public void setIdPosicion(int idPosicion) { this.idPosicion = idPosicion; }
    public void setNombrePosicion(String nombrePosicion) { this.nombrePosicion = nombrePosicion; }

    @Override
    public String toString() {
        return nombrePosicion;
    }
}