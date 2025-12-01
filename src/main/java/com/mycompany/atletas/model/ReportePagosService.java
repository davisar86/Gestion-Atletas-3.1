/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Admin
 */
public class ReportePagosService {

    private final AtletaDAO atletaDAO;
    private final MembresiaDAO membDAO;
    private final PagoMensualDAO pagoDAO;

    public ReportePagosService() {
        this.atletaDAO = new AtletaDAO();
        this.membDAO = new MembresiaDAO();
        this.pagoDAO = new PagoMensualDAO();
    }

    // =====================================================
    // REPORTE DE PAGOS HASTA LA FECHA PARA UN ATLETA
    // =====================================================
    /**
     * Genera un resumen profesional de pagos para un atleta.
     *
     * Reglas:
     * - Usa la fecha actual del sistema.
     * - Si el año es menor al actual → muestra enero–diciembre (12 meses).
     * - Si el año es el actual → muestra enero–MES_ACTUAL.
     * - Si no existe atleta → retorna null.
     * - Si no tiene membresía activa → muestra "Sin membresia".
     */
    public ResumenPagosAnualesAtleta generarResumenPagosAtleta(int idAtleta, int anio) {

        if (idAtleta <= 0 || anio <= 0) {
            return null;
        }

        // 1) Obtener atleta
        Atleta atleta = atletaDAO.buscarPorId(idAtleta);
        if (atleta == null) {
            return null;
        }

        String nombreAtleta = atleta.getNombre();
        String estadoActualAtleta = atleta.getEstado() == null ? "" : atleta.getEstado();

        // 2) Determinar límite de meses
        LocalDate hoy = LocalDate.now();
        int anioActual = hoy.getYear();
        int mesActual = hoy.getMonthValue();

        int mesLimite;
        if (anio < anioActual) {
            mesLimite = 12;
        } else if (anio == anioActual) {
            mesLimite = mesActual;
        } else {
            mesLimite = 0;
        }

        List<DetallePagoMensualReporte> detalles = new ArrayList<>();

        double totalPagado = 0.0;
        double totalPendiente = 0.0;
        double totalAtrasado = 0.0;

        int mesesPagados = 0;
        int mesesPendientes = 0;
        int mesesAtrasados = 0;
        int mesesSinRegistro = 0;

        // 3) Obtener membresía activa
        Membresia mActiva = membDAO.obtenerMembresiaActiva(idAtleta);

        if (mActiva == null) {
            // No tiene membresía activa
            for (int mes = 1; mes <= mesLimite; mes++) {
                detalles.add(new DetallePagoMensualReporte(
                        mes,
                        nombreMes(mes),
                        "Sin membresia",
                        0.0,
                        ""
                ));
                mesesSinRegistro++;
            }

            return new ResumenPagosAnualesAtleta(
                    idAtleta,
                    nombreAtleta,
                    anio,
                    detalles,
                    totalPagado,
                    totalPendiente,
                    totalAtrasado,
                    mesesPagados,
                    mesesPendientes,
                    mesesAtrasados,
                    mesesSinRegistro,
                    "Sin membresia"
            );
        }

        // 4) Pagos registrados para ese año
        List<PagoMensual> pagos = pagoDAO.obtenerPagosPorMembresiaYAnio(
                mActiva.getIdMembresia(),
                anio
        );

        Map<Integer, PagoMensual> mapaPorMes = new HashMap<>();
        for (PagoMensual p : pagos) {
            mapaPorMes.put(p.getMes(), p);
        }

        // 5) Construir el detalle mes a mes
        for (int mes = 1; mes <= mesLimite; mes++) {

            PagoMensual p = mapaPorMes.get(mes);

            String estadoPago;
            double monto;
            String fechaPago;

            if (p == null) {
                estadoPago = "Sin registro";
                monto = 0.0;
                fechaPago = "";
                mesesSinRegistro++;
            } else {
                estadoPago = p.getEstadoPago() == null ? "" : p.getEstadoPago();
                monto = p.getMonto();
                fechaPago = p.getFechaPago() == null ? "" : p.getFechaPago();

                switch (estadoPago.toLowerCase()) {
                    case "pagado" -> {
                        mesesPagados++;
                        totalPagado += monto;
                    }
                    case "pendiente" -> {
                        mesesPendientes++;
                        totalPendiente += monto;
                    }
                    case "atrasado" -> {
                        mesesAtrasados++;
                        totalAtrasado += monto;
                    }
                    default -> mesesSinRegistro++;
                }
            }

            detalles.add(new DetallePagoMensualReporte(
                    mes,
                    nombreMes(mes),
                    estadoPago,
                    monto,
                    fechaPago
            ));
        }

        String estadoReporte = estadoActualAtleta == null || estadoActualAtleta.isBlank()
                ? "Desconocido"
                : estadoActualAtleta;

        return new ResumenPagosAnualesAtleta(
                idAtleta,
                nombreAtleta,
                anio,
                detalles,
                totalPagado,
                totalPendiente,
                totalAtrasado,
                mesesPagados,
                mesesPendientes,
                mesesAtrasados,
                mesesSinRegistro,
                estadoReporte
        );
    }

    // =====================================================
    // Helper: nombre de mes
    // =====================================================
    private String nombreMes(int mes) {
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