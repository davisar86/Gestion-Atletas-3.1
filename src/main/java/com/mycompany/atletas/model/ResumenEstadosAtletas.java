/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.model;

/**
 *
 * @author Admin
 */
public class ResumenEstadosAtletas {

    private final int totalActivos;
    private final int totalInactivos;

    public ResumenEstadosAtletas(int totalActivos, int totalInactivos) {
        this.totalActivos = totalActivos;
        this.totalInactivos = totalInactivos;
    }

    public int getTotalActivos() {
        return totalActivos;
    }

    public int getTotalInactivos() {
        return totalInactivos;
    }

    @Override
    public String toString() {
        return "ResumenEstadosAtletas{" +
                "totalActivos=" + totalActivos +
                ", totalInactivos=" + totalInactivos +
                '}';
    }
}
