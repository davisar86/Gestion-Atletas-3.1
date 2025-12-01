/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.controller;

import com.mycompany.atletas.model.ConexionBD;
import com.mycompany.atletas.model.Membresia;
import com.mycompany.atletas.model.MembresiaService;
import com.mycompany.atletas.model.PagoMensual;
import com.mycompany.atletas.model.PagoMensualService;

import com.mycompany.atletas.model.*;
import java.util.List;

/**
 * Pruebas de consola para el modulo de pagos mensuales.
 */
public class PagoMensualControllerPruebas {

    public static void main(String[] args) {

        // 1) Inicializar BD y datos de ejemplo
        ConexionBD.inicializarBaseDatos();
        ConexionBD.insertarDatosEjemplo();

        MembresiaService membService = new MembresiaService();
        PagoMensualService pagoService = new PagoMensualService();
        AtletaDAO atletaDAO = new AtletaDAO();

        int idAtletaPrueba = 1;
        int anioPrueba = 2024;

        System.out.println();
        System.out.println("========== PRUEBAS DEL MODULO PAGOS MENSUALES ==========");
        System.out.println();

        // Obtener membresía activa
        Membresia mActiva = membService.obtenerActiva(idAtletaPrueba);
        if (mActiva == null) {
            System.out.println("No hay membresia activa para el atleta.");
            return;
        }

        int idMembresia = mActiva.getIdMembresia();

        // -------------------------------------------------------
        // PRUEBA 1: PAGOS EXISTENTES
        // -------------------------------------------------------
        System.out.println("---- PRUEBA 1: PAGOS EXISTENTES ----");
        imprimirPagos(pagoService.listarPagosPorMembresiaYAnio(idMembresia, anioPrueba));
        System.out.println();

        // -------------------------------------------------------
        // PRUEBA 2: REGISTRAR PAGO PAGADO
        // -------------------------------------------------------
        System.out.println("---- PRUEBA 2: REGISTRAR PAGO PAGADO (MES 4) ----");
        String r2 = pagoService.registrarPago(idMembresia, 4, anioPrueba, 10.0, "10/04/" + anioPrueba);
        System.out.println("Resultado: " + r2);
        imprimirPagos(pagoService.listarPagosPorMembresiaYAnio(idMembresia, anioPrueba));
        System.out.println();

        // -------------------------------------------------------
        // PRUEBA 3: PAGO PENDIENTE
        // -------------------------------------------------------
        System.out.println("---- PRUEBA 3: REGISTRAR PAGO PENDIENTE (MES 5) ----");
        String r3 = pagoService.registrarPago(idMembresia, 5, anioPrueba, 10.0, "");
        System.out.println("Resultado: " + r3);
        imprimirPagos(pagoService.listarPagosPorMembresiaYAnio(idMembresia, anioPrueba));
        System.out.println();

        // -------------------------------------------------------
        // PRUEBA 4: MES INVALIDO
        // -------------------------------------------------------
        System.out.println("---- PRUEBA 4: MES INVALIDO (13) ----");
        String r4 = pagoService.registrarPago(idMembresia, 13, anioPrueba, 10.0, "01/01/" + anioPrueba);
        System.out.println("Resultado: " + r4);
        System.out.println();

        // -------------------------------------------------------
        // PRUEBA 5: FECHA INVALIDA
        // -------------------------------------------------------
        System.out.println("---- PRUEBA 5: FECHA INVALIDA (31/02) ----");
        String r5 = pagoService.registrarPago(idMembresia, 6, anioPrueba, 10.0, "31/02/" + anioPrueba);
        System.out.println("Resultado: " + r5);
        System.out.println();

        // -------------------------------------------------------
        // PRUEBA 6: MONTO NEGATIVO
        // -------------------------------------------------------
        System.out.println("---- PRUEBA 6: MONTO NEGATIVO ----");
        String r6 = pagoService.registrarPago(idMembresia, 7, anioPrueba, -5.0, "01/07/" + anioPrueba);
        System.out.println("Resultado: " + r6);
        System.out.println();

        // -------------------------------------------------------
        // PRUEBA 7: OBTENER PAGO ESPECIFICO
        // -------------------------------------------------------
        System.out.println("---- PRUEBA 7: OBTENER PAGO ESPECIFICO (MES 4) ----");
        PagoMensual pago4 = pagoService.obtenerPago(idMembresia, 4, anioPrueba);
        System.out.println("Pago mes 4 = " + pago4);
        System.out.println();

        // -------------------------------------------------------
        // PRUEBA 8: AÑO SIN PAGOS
        // -------------------------------------------------------
        System.out.println("---- PRUEBA 8: AÑO SIN PAGOS (2025) ----");
        imprimirPagos(pagoService.listarPagosPorMembresiaYAnio(idMembresia, 2025));
        System.out.println();


        // =======================================================
        // NUEVAS PRUEBAS PROFESIONALES DE ESTADO DEL ATLETA
        // =======================================================

        // Forzamos 3 meses atrasados
        System.out.println("---- PRUEBA 9: CREAR 3 MESES ATRASADOS ----");
        pagoService.registrarPago(idMembresia, 1, anioPrueba, 10, ""); // Pendiente
        pagoService.registrarPago(idMembresia, 2, anioPrueba, 10, ""); // Pendiente
        pagoService.registrarPago(idMembresia, 3, anioPrueba, 10, ""); // Pendiente

        // Convertimos a atrasado manualmente (en consola o interfaz futura)
        pagoDAOActualizarEstado(idMembresia, 1, anioPrueba, "Atrasado");
        pagoDAOActualizarEstado(idMembresia, 2, anioPrueba, "Atrasado");
        pagoDAOActualizarEstado(idMembresia, 3, anioPrueba, "Atrasado");

        imprimirPagos(pagoService.listarPagosPorMembresiaYAnio(idMembresia, anioPrueba));
        System.out.println();

        // -------------------------------------------------------
        // PRUEBA 10: CONTAR MESES ATRASADOS
        // -------------------------------------------------------
        System.out.println("---- PRUEBA 10: CONTAR MESES ATRASADOS ----");
        int atrasos = pagoService.contarMesesAtrasados(idMembresia, anioPrueba);
        System.out.println("Meses atrasados = " + atrasos);
        System.out.println();

        // -------------------------------------------------------
        // PRUEBA 11: RE-CALCULAR ESTADO DEL ATLETA
        // -------------------------------------------------------
        System.out.println("---- PRUEBA 11: RE-CALCULAR ESTADO ATLETA ----");
        pagoService.recalcularEstadoAtleta(idAtletaPrueba, anioPrueba);
        System.out.println("Nuevo estado atleta = " +
                atletaDAO.buscarPorId(idAtletaPrueba).getEstado());
        System.out.println();

        // -------------------------------------------------------
        // PRUEBA 12: RE-CALCULAR ESTADO GENERAL
        // -------------------------------------------------------
        System.out.println("---- PRUEBA 12: RE-CALCULAR ESTADO GENERAL ----");
        pagoService.recalcularEstadoGeneral(anioPrueba);
        System.out.println("Estado atleta despues del recalculo general = " +
                atletaDAO.buscarPorId(idAtletaPrueba).getEstado());
        System.out.println();

        System.out.println("========== FIN PRUEBAS PAGOS MENSUALES ==========");
    }


    // ===================================================
    // Helper: actualizar estadoPago directamente (solo para pruebas)
    // ===================================================
    private static void pagoDAOActualizarEstado(int idMembresia, int mes, int anio, String estado) {
        PagoMensualDAO dao = new PagoMensualDAO();
        PagoMensual p = dao.obtenerPago(idMembresia, mes, anio);
        if (p != null) {
            dao.registrarPago(idMembresia, mes, anio, p.getMonto(), p.getFechaPago(), estado);
        }
    }

    // ===================================================
    // Imprimir pagos
    // ===================================================
    private static void imprimirPagos(List<PagoMensual> pagos) {
        if (pagos == null || pagos.isEmpty()) {
            System.out.println("No hay pagos registrados para ese anio.");
            return;
        }

        System.out.println("Mes        | Estado      | Monto | FechaPago");
        for (PagoMensual p : pagos) {
            System.out.println(String.format(
                    "%-10s | %-10s | %5.2f | %s",
                    nombreMes(p.getMes()),
                    p.getEstadoPago(),
                    p.getMonto(),
                    p.getFechaPago() == null ? "" : p.getFechaPago()
            ));
        }
    }

    private static String nombreMes(int mes) {
        return switch (mes) {
            case 1 -> "Enero";
            case 2 -> "Febrero";
            case 3 -> "Marzo";
            case 4 -> "Abril";
            case 5 -> "Mayo";
            case 6 -> "Junio";
            case 7 -> "Julio";
            case 8 -> "Agosto";
            case 9 -> "Setiembre";
            case 10 -> "Octubre";
            case 11 -> "Noviembre";
            case 12 -> "Diciembre";
            default -> "Mes?";
        };
    }
}