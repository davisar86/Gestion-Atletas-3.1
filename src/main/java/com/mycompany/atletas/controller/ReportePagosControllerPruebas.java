/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.controller;

import com.mycompany.atletas.model.*;
/**
 *
 * @author Admin
 */
public class ReportePagosControllerPruebas {

    public static void main(String[] args) {

        // Inicializa BD sin borrar nada (modo real)
        ConexionBD.inicializarBaseDatos();

        ReportePagosService reporteService = new ReportePagosService();

        int idAtleta = 1;   // cámbialo según convenga
        int anio = 2024;

        System.out.println("\n========== REPORTE ANUAL DE PAGOS ==========\n");

        ResumenPagosAnualesAtleta resumen =
                reporteService.generarResumenPagosAtleta(idAtleta, anio);

        if (resumen == null) {
            System.out.println("No se pudo generar el reporte.");
            return;
        }

        System.out.println("Atleta: " + resumen.getNombreAtleta());
        System.out.println("Año: " + resumen.getAnio());
        System.out.println("Estado actual: " + resumen.getEstadoAtleta());
        System.out.println("--------------------------------------------");
        System.out.println("Mes | Estado | Monto | FechaPago");
        System.out.println("--------------------------------------------");

        for (DetallePagoMensualReporte det : resumen.getDetalles()) {
            System.out.printf("%-10s %-12s %6.2f %10s\n",
                    det.getNombreMes(),
                    det.getEstadoPago(),
                    det.getMonto(),
                    det.getFechaPago());
        }

        System.out.println("\n--- Totales ---");
        System.out.println("Pagado:     " + resumen.getTotalPagado());
        System.out.println("Pendiente:  " + resumen.getTotalPendiente());
        System.out.println("Atrasado:   " + resumen.getTotalAtrasado());

        System.out.println("\n========== FIN REPORTE ==========");
    }
}