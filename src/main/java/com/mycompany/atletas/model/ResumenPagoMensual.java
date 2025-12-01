/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.model;

/**
 *
 * @author Admin
 */
public class ResumenPagoMensual {

    private final int mes;        // 1-12
    private final int anio;
    private final double monto;
    private final String estadoPago;  // Pagado / Pendiente / Atrasado / Sin registro
    private final String fechaPago;   // "" si no aplica

    public ResumenPagoMensual(int mes,
                              int anio,
                              double monto,
                              String estadoPago,
                              String fechaPago) {
        this.mes = mes;
        this.anio = anio;
        this.monto = monto;
        this.estadoPago = estadoPago;
        this.fechaPago = fechaPago;
    }

    public int getMes() {
        return mes;
    }

    public int getAnio() {
        return anio;
    }

    public double getMonto() {
        return monto;
    }

    public String getEstadoPago() {
        return estadoPago;
    }

    public String getFechaPago() {
        return fechaPago;
    }

    @Override
    public String toString() {
        return "ResumenPagoMensual{" +
                "mes=" + mes +
                ", anio=" + anio +
                ", monto=" + monto +
                ", estadoPago='" + estadoPago + '\'' +
                ", fechaPago='" + fechaPago + '\'' +
                '}';
    }
    
}