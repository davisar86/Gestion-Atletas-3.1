/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.model;

/**
 *
 * @author Admin
 */
public class DetallePagoMensualReporte {

    private final int mes;          // 1-12
    private final String nombreMes; // "Enero", "Febrero", ...
    private final String estadoPago; // Pagado / Pendiente / Atrasado / Sin registro
    private final double monto;
    private final String fechaPago;  // "" si no aplica

    public DetallePagoMensualReporte(int mes,
                                     String nombreMes,
                                     String estadoPago,
                                     double monto,
                                     String fechaPago) {
        this.mes = mes;
        this.nombreMes = nombreMes;
        this.estadoPago = estadoPago;
        this.monto = monto;
        this.fechaPago = fechaPago;
    }

    public int getMes() {
        return mes;
    }

    public String getNombreMes() {
        return nombreMes;
    }

    public String getEstadoPago() {
        return estadoPago;
    }

    public double getMonto() {
        return monto;
    }

    public String getFechaPago() {
        return fechaPago;
    }

    @Override
    public String toString() {
        return "DetallePagoMensualReporte{" +
                "mes=" + mes +
                ", nombreMes='" + nombreMes + '\'' +
                ", estadoPago='" + estadoPago + '\'' +
                ", monto=" + monto +
                ", fechaPago='" + fechaPago + '\'' +
                '}';
    }
}