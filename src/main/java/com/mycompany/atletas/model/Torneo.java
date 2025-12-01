package com.mycompany.atletas.model;

/**
 * Representa un torneo deportivo.
 * Mapea la tabla 'torneos'.
 */
public class Torneo {

    private int idTorneo;
    private String nombreTorneo;
    private String esNacional; // "Si" o "No"
    private int anio;

    public Torneo() {
    }

    public Torneo(int idTorneo, String nombreTorneo, String esNacional, int anio) {
        this.idTorneo = idTorneo;
        this.nombreTorneo = nombreTorneo;
        this.esNacional = esNacional;
        this.anio = anio;
    }

    // --- Getters ---
    public int getIdTorneo() { return idTorneo; }
    public String getNombreTorneo() { return nombreTorneo; }
    public String getEsNacional() { return esNacional; }
    public int getAnio() { return anio; }

    // --- Setters ---
    public void setIdTorneo(int idTorneo) { this.idTorneo = idTorneo; }
    public void setNombreTorneo(String nombreTorneo) { this.nombreTorneo = nombreTorneo; }
    public void setEsNacional(String esNacional) { this.esNacional = esNacional; }
    public void setAnio(int anio) { this.anio = anio; }

    @Override
    public String toString() {
        return nombreTorneo + " (" + anio + ")";
    }
}