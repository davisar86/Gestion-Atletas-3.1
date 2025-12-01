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
public class ReporteGeneralAtletas {

    // ================================
    // 1) DTO para resumen de atleta
    // ================================
    public static class AtletaResumen {
        public int id;
        public String nombre;
        public String estado;
        public int mesesAtrasados;
        public double totalAdeudado;

        public AtletaResumen(int id,
                             String nombre,
                             String estado,
                             int mesesAtrasados,
                             double totalAdeudado) {
            this.id = id;
            this.nombre = nombre;
            this.estado = estado;
            this.mesesAtrasados = mesesAtrasados;
            this.totalAdeudado = totalAdeudado;
        }
    }

    // ========================================
    // 2) DTO para detalle de atletas con atrasos
    // ========================================
    public static class AtletaAtrasosDetalle {
        public int id;
        public String nombre;
        public int mesesAtrasados;
        public double totalAdeudado;

        public AtletaAtrasosDetalle(int id,
                                    String nombre,
                                    int mesesAtrasados,
                                    double totalAdeudado) {
            this.id = id;
            this.nombre = nombre;
            this.mesesAtrasados = mesesAtrasados;
            this.totalAdeudado = totalAdeudado;
        }
    }

    // ================================
    // 3) Contenedor del reporte general
    // ================================
    public List<AtletaResumen> activos;
    public List<AtletaResumen> inactivos;
    public List<AtletaAtrasosDetalle> conAtrasos;

    public ReporteGeneralAtletas(List<AtletaResumen> activos,
                                 List<AtletaResumen> inactivos,
                                 List<AtletaAtrasosDetalle> conAtrasos) {
        this.activos = activos;
        this.inactivos = inactivos;
        this.conAtrasos = conAtrasos;
    }
}


