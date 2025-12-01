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
 * Servicio para generar un reporte general de atletas:
 * - Lista de activos
 * - Lista de inactivos
 * - Lista de atletas con atrasos (resumen)
 *
 * La lógica de atrasos solo considera meses hasta la fecha actual
 * si el año del reporte es el año actual.
 */

public class ReporteGeneralAtletasService {

    private final AtletaDAO atletaDAO;
    private final MembresiaDAO membDAO;
    private final PagoMensualDAO pagoDAO;

    public ReporteGeneralAtletasService() {
        this.atletaDAO = new AtletaDAO();
        this.membDAO = new MembresiaDAO();
        this.pagoDAO = new PagoMensualDAO();
    }

    /**
     * Genera el reporte general para un año dado.
     * - Usa la fecha actual para cortar los meses (enero..mesActual) si es el año actual.
     * - Si el año es anterior al actual, toma los 12 meses completos.
     */
    public ReporteGeneralAtletas generarReporteGeneral(int anio) {

        if (anio <= 0) {
            return new ReporteGeneralAtletas(
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>()
            );
        }

        LocalDate hoy = LocalDate.now();
        int mesActual = (anio == hoy.getYear()) ? hoy.getMonthValue() : 12;

        List<ReporteGeneralAtletas.AtletaResumen> activos = new ArrayList<>();
        List<ReporteGeneralAtletas.AtletaResumen> inactivos = new ArrayList<>();
        List<ReporteGeneralAtletas.AtletaAtrasosDetalle> conAtrasos = new ArrayList<>();

        // Recorremos todos los atletas de la BD
        List<Atleta> atletas = atletaDAO.listarTodos();
        for (Atleta a : atletas) {

            int idAtleta = a.getId();
            String nombre = a.getNombre();
            String estado = a.getEstado() == null ? "" : a.getEstado();

            // Buscar membresía activa
            Membresia mActiva = membDAO.obtenerMembresiaActiva(idAtleta);
            int mesesAtrasados = 0;
            double totalAdeudado = 0.0;

            if (mActiva != null) {
                // Pagos de ese año para la membresía
                List<PagoMensual> pagos = pagoDAO.obtenerPagosPorMembresiaYAnio(
                        mActiva.getIdMembresia(), anio
                );

                // Contar solo meses hasta mesActual
                for (PagoMensual p : pagos) {
                    int mesPago = p.getMes();
                    if (mesPago < 1 || mesPago > mesActual) {
                        // Mes futuro (si es el año actual) o fuera de rango
                        continue;
                    }

                    String estadoPago = p.getEstadoPago() == null ? "" : p.getEstadoPago();
                    if (estadoPago.equalsIgnoreCase("Atrasado")) {
                        mesesAtrasados++;
                        totalAdeudado += p.getMonto();
                    }
                }
            }

            // Construimos el resumen de ese atleta
            ReporteGeneralAtletas.AtletaResumen resumen =
                    new ReporteGeneralAtletas.AtletaResumen(
                            idAtleta,
                            nombre,
                            estado,
                            mesesAtrasados,
                            totalAdeudado
                    );

            // Lo agregamos al grupo según su estado actual
            if ("Activo".equalsIgnoreCase(estado)) {
                activos.add(resumen);
            } else {
                inactivos.add(resumen);
            }

            // Si tiene atrasos, lo agregamos también al listado especial
            if (mesesAtrasados > 0 && totalAdeudado > 0) {
                ReporteGeneralAtletas.AtletaAtrasosDetalle det =
                        new ReporteGeneralAtletas.AtletaAtrasosDetalle(
                                idAtleta,
                                nombre,
                                mesesAtrasados,
                                totalAdeudado
                        );
                conAtrasos.add(det);
            }
        }

        return new ReporteGeneralAtletas(activos, inactivos, conAtrasos);
    }
}