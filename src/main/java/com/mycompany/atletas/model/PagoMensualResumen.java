/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.model;

/**
 *
 * @author Admin
 */
public class PagoMensualResumen {

    private final int mes;
    private final int anio;
    private final double monto;
    private final String estadoPago;
    private final String fechaPago;

    public PagoMensualResumen(int mes, int anio, double monto, String estadoPago, String fechaPago) {
        this.mes = mes;
        this.anio = anio;
        this.monto = monto;
        this.estadoPago = estadoPago;
        this.fechaPago = fechaPago;
    }

    public int getMes() { return mes; }
    public int getAnio() { return anio; }
    public double getMonto() { return monto; }
    public String getEstadoPago() { return estadoPago; }
    public String getFechaPago() { return fechaPago; }

    @Override
    public String toString() {
        return mes + "/" + anio + " | " + estadoPago + " | " + monto + " | " + fechaPago;
    }
}
