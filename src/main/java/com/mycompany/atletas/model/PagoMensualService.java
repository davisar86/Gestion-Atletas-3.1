/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.model;

import com.mycompany.atletas.util.Validador;
import java.util.List;

/**
 * Servicio para manejar la logica de pagos mensuales:
 * - Validar datos basicos
 * - Decidir el estado del pago (Pagado / Pendiente)
 * - Delegar la persistencia al DAO
 */
public class PagoMensualService {

    private final PagoMensualDAO pagoDAO;
    private final MembresiaDAO membDAO;
    private final AtletaDAO atletaDAO;

    public PagoMensualService() {
        this.pagoDAO = new PagoMensualDAO();
        this.membDAO = new MembresiaDAO();
        this.atletaDAO = new AtletaDAO();
    }

    // ===================================================
    // REGISTRAR O ACTUALIZAR PAGO
    // ===================================================
    /**
     * Registra o actualiza un pago mensual.
     * Regla:
     *  - Si hay fechaPago -> estado = "Pagado"
     *  - Si no hay fechaPago -> estado = "Pendiente"
     *
     * @return null si todo bien, o mensaje de error si algo esta mal.
     */
    public String registrarPago(int idMembresia,
                                int mes,
                                int anio,
                                double monto,
                                String fechaPago) {

        if (idMembresia <= 0) {
            return "ID de membresia invalido.";
        }

        if (mes < 1 || mes > 12) {
            return "El mes debe estar entre 1 y 12.";
        }

        if (anio <= 0) {
            return "El anio del pago no es valido.";
        }

        if (monto < 0) {
            return "El monto del pago no puede ser negativo.";
        }

        String fechaLimpia = "";
        String estado;

        if (fechaPago != null && !fechaPago.trim().isEmpty()) {
            fechaLimpia = fechaPago.trim();
            if (!Validador.esFechaValida(fechaLimpia)) {
                return "La fecha de pago no es valida (dd/MM/yyyy).";
            }
            estado = "Pagado";
        } else {
            // sin fecha => pendiente
            estado = "Pendiente";
        }

        boolean ok = pagoDAO.registrarPago(
                idMembresia,
                mes,
                anio,
                monto,
                fechaLimpia,
                estado
        );

        if (!ok) {
            return "No se pudo registrar el pago en la base de datos.";
        }

        return null; // sin errores
    }

    // ===================================================
    // OBTENER UN PAGO ESPECIFICO
    // ===================================================
    public PagoMensual obtenerPago(int idMembresia, int mes, int anio) {
        if (idMembresia <= 0 || mes < 1 || mes > 12 || anio <= 0) {
            return null;
        }
        return pagoDAO.obtenerPago(idMembresia, mes, anio);
    }

    // ===================================================
    // LISTAR PAGOS POR MEMBRESIA Y ANIO
    // ===================================================
    public List<PagoMensual> listarPagosPorMembresiaYAnio(int idMembresia, int anio) {
        if (idMembresia <= 0 || anio <= 0) {
            return List.of();
        }
        return pagoDAO.obtenerPagosPorMembresiaYAnio(idMembresia, anio);
    }

    // ===================================================
    // CONTAR MESES ATRASADOS EN UN ANIO
    // ===================================================
    public int contarMesesAtrasados(int idMembresia, int anio) {
        if (idMembresia <= 0 || anio <= 0) {
            return 0;
        }

        List<PagoMensual> pagos = pagoDAO.obtenerPagosPorMembresiaYAnio(idMembresia, anio);
        int contador = 0;

        for (PagoMensual p : pagos) {
            if (p.getEstadoPago() != null &&
                p.getEstadoPago().equalsIgnoreCase("Atrasado")) {
                contador++;
            }
        }

        return contador;
    }

    // ===================================================
    // RE-CALCULAR ESTADO DE UN ATLETA
    // ===================================================
    /**
     * Aplica la regla:
     *  - Si tiene 3 o mas meses ATRASADOS en el anio -> estado = "Inactivo"
     *  - Si tiene menos de 3 meses atrasados -> estado = "Activo"
     *
     * @return null si todo bien, o mensaje de error si algo falla.
     */
    public String recalcularEstadoAtleta(int idAtleta, int anio) {

        if (idAtleta <= 0 || anio <= 0) {
            return "Datos invalidos para recalcular estado.";
        }

        Atleta atleta = atletaDAO.buscarPorId(idAtleta);
        if (atleta == null) {
            return "El atleta no existe.";
        }

        // buscamos la membresia activa
        Membresia mActiva = membDAO.obtenerMembresiaActiva(idAtleta);
        if (mActiva == null) {
            // opcion profesional: si no tiene membresia activa, lo marcamos inactivo
            boolean okEstado = atletaDAO.actualizarEstado(idAtleta, "Inactivo");
            if (!okEstado) {
                return "No se pudo actualizar el estado del atleta en la base de datos.";
            }
            return null;
        }

        // contamos los meses atrasados
        int atrasos = contarMesesAtrasados(mActiva.getIdMembresia(), anio);

        String nuevoEstado = (atrasos >= 3) ? "Inactivo" : "Activo";

        boolean ok = atletaDAO.actualizarEstado(idAtleta, nuevoEstado);
        if (!ok) {
            return "No se pudo actualizar el estado del atleta en la base de datos.";
        }

        return null; // todo bien
    }

    // ===================================================
    // RE-CALCULAR ESTADO PARA TODOS LOS ATLETAS
    // ===================================================
    /**
     * Recorre todos los atletas y aplica la regla de estado
     * para el anio indicado.
     */
    public void recalcularEstadoGeneral(int anio) {
        if (anio <= 0) {
            return;
        }

        List<Atleta> atletas = atletaDAO.listarTodos();
        for (Atleta a : atletas) {
            // ignoramos el mensaje, pero se podria guardar en un log
            recalcularEstadoAtleta(a.getId(), anio);
        }
    }
    
    
}
