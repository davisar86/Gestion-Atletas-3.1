/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.model;

import java.util.List;

/**
 *
 * @author Admin
 */
public class ResumenPagosAnualesAtleta {

    private final int idAtleta;
    private final String nombreAtleta;
    private final int anio;

    private final List<DetallePagoMensualReporte> detalles;

    private final double totalPagado;
    private final double totalPendiente;
    private final double totalAtrasado;

    private final int mesesPagados;
    private final int mesesPendientes;
    private final int mesesAtrasados;
    private final int mesesSinRegistro;

    private final String estadoAtleta; // Activo / Inactivo / Sin membresia

    public ResumenPagosAnualesAtleta(int idAtleta,
                                     String nombreAtleta,
                                     int anio,
                                     List<DetallePagoMensualReporte> detalles,
                                     double totalPagado,
                                     double totalPendiente,
                                     double totalAtrasado,
                                     int mesesPagados,
                                     int mesesPendientes,
                                     int mesesAtrasados,
                                     int mesesSinRegistro,
                                     String estadoAtleta) {
        this.idAtleta = idAtleta;
        this.nombreAtleta = nombreAtleta;
        this.anio = anio;
        this.detalles = detalles;
        this.totalPagado = totalPagado;
        this.totalPendiente = totalPendiente;
        this.totalAtrasado = totalAtrasado;
        this.mesesPagados = mesesPagados;
        this.mesesPendientes = mesesPendientes;
        this.mesesAtrasados = mesesAtrasados;
        this.mesesSinRegistro = mesesSinRegistro;
        this.estadoAtleta = estadoAtleta;
    }

    public int getIdAtleta() {
        return idAtleta;
    }

    public String getNombreAtleta() {
        return nombreAtleta;
    }

    public int getAnio() {
        return anio;
    }

    public List<DetallePagoMensualReporte> getDetalles() {
        return detalles;
    }

    public double getTotalPagado() {
        return totalPagado;
    }

    public double getTotalPendiente() {
        return totalPendiente;
    }

    public double getTotalAtrasado() {
        return totalAtrasado;
    }

    public int getMesesPagados() {
        return mesesPagados;
    }

    public int getMesesPendientes() {
        return mesesPendientes;
    }

    public int getMesesAtrasados() {
        return mesesAtrasados;
    }

    public int getMesesSinRegistro() {
        return mesesSinRegistro;
    }

    public String getEstadoAtleta() {
        return estadoAtleta;
    }

    @Override
    public String toString() {
        return "ResumenPagosAnualesAtleta{" +
                "idAtleta=" + idAtleta +
                ", nombreAtleta='" + nombreAtleta + '\'' +
                ", anio=" + anio +
                ", totalPagado=" + totalPagado +
                ", totalPendiente=" + totalPendiente +
                ", totalAtrasado=" + totalAtrasado +
                ", mesesPagados=" + mesesPagados +
                ", mesesPendientes=" + mesesPendientes +
                ", mesesAtrasados=" + mesesAtrasados +
                ", mesesSinRegistro=" + mesesSinRegistro +
                ", estadoAtleta='" + estadoAtleta + '\'' +
                '}';
    }
}