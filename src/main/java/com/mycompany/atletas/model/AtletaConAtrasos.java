/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.model;

/**
 *
 * @author Admin
 */
public class AtletaConAtrasos {

    private final int idAtleta;
    private final String nombreAtleta;
    private final int mesesAtrasados;
    private final String estadoActual;  // Activo / Inactivo

    public AtletaConAtrasos(int idAtleta,
                            String nombreAtleta,
                            int mesesAtrasados,
                            String estadoActual) {
        this.idAtleta = idAtleta;
        this.nombreAtleta = nombreAtleta;
        this.mesesAtrasados = mesesAtrasados;
        this.estadoActual = estadoActual;
    }

    public int getIdAtleta() {
        return idAtleta;
    }

    public String getNombreAtleta() {
        return nombreAtleta;
    }

    public int getMesesAtrasados() {
        return mesesAtrasados;
    }

    public String getEstadoActual() {
        return estadoActual;
    }

    @Override
    public String toString() {
        return "AtletaConAtrasos{" +
                "idAtleta=" + idAtleta +
                ", nombreAtleta='" + nombreAtleta + '\'' +
                ", mesesAtrasados=" + mesesAtrasados +
                ", estadoActual='" + estadoActual + '\'' +
                '}';
    }
}
