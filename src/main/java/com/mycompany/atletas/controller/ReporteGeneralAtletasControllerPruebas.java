/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.controller;

import com.mycompany.atletas.model.ConexionBD;
import com.mycompany.atletas.model.ReporteGeneralAtletas;
import com.mycompany.atletas.model.ReporteGeneralAtletasService;

/**
 *
 * @author Admin
 */
public class ReporteGeneralAtletasControllerPruebas {

    public static void main(String[] args) {

        // 1) Inicializar BD y datos de ejemplo (modo real)
        ConexionBD.inicializarBaseDatos();
        ConexionBD.insertarDatosEjemplo();

        // 2) Crear servicio de reportes
        ReporteGeneralAtletasService service = new ReporteGeneralAtletasService();

        // Puedes usar el año que quieras probar, por ejemplo 2024
        int anio = 2024;

        ReporteGeneralAtletas reporte = service.generarReporteGeneral(anio);

        System.out.println();
        System.out.println("========== REPORTE GENERAL DE ATLETAS ==========");
        System.out.println("Año: " + anio);
        System.out.println("===============================================");
        System.out.println();

        // --------- ATLETAS ACTIVOS ---------
        System.out.println("---- ATLETAS ACTIVOS ----");
        if (reporte.activos.isEmpty()) {
            System.out.println("No hay atletas activos.");
        } else {
            System.out.printf("%-4s %-25s %-10s %-15s%n",
                    "ID", "Nombre", "MesesAtraso", "TotalAdeudado");
            for (ReporteGeneralAtletas.AtletaResumen ar : reporte.activos) {
                System.out.printf("%-4d %-25s %-10d %-15.2f%n",
                        ar.id, ar.nombre, ar.mesesAtrasados, ar.totalAdeudado);
            }
        }
        System.out.println();

        // --------- ATLETAS INACTIVOS ---------
        System.out.println("---- ATLETAS INACTIVOS ----");
        if (reporte.inactivos.isEmpty()) {
            System.out.println("No hay atletas inactivos.");
        } else {
            System.out.printf("%-4s %-25s %-10s %-15s%n",
                    "ID", "Nombre", "MesesAtraso", "TotalAdeudado");
            for (ReporteGeneralAtletas.AtletaResumen ar : reporte.inactivos) {
                System.out.printf("%-4d %-25s %-10d %-15.2f%n",
                        ar.id, ar.nombre, ar.mesesAtrasados, ar.totalAdeudado);
            }
        }
        System.out.println();

        // --------- ATLETAS CON ATRASOS (RESUMEN) ---------
        System.out.println("---- ATLETAS CON ATRASOS (RESUMEN) ----");
        if (reporte.conAtrasos.isEmpty()) {
            System.out.println("No hay atletas con atrasos en este año.");
        } else {
            System.out.printf("%-4s %-25s %-10s %-15s%n",
                    "ID", "Nombre", "MesesAtraso", "TotalAdeudado");
            for (ReporteGeneralAtletas.AtletaAtrasosDetalle det : reporte.conAtrasos) {
                System.out.printf("%-4d %-25s %-10d %-15.2f%n",
                        det.id, det.nombre, det.mesesAtrasados, det.totalAdeudado);
            }
        }

        System.out.println();
        System.out.println("========== FIN REPORTE GENERAL ==========");
        System.out.println();
    }
}