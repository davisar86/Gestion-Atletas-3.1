/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.controller;


import com.mycompany.atletas.model.Atleta;
import com.mycompany.atletas.model.ConexionBD;
import com.mycompany.atletas.model.FiltroAtletasService;
import java.util.List;

/**
 *
 * @author Admin
 */
public class FiltroAtletasControllerPruebas {

    public static void main(String[] args) {

        // 1) Inicializar BD (modo real, sin borrar datos)
        ConexionBD.inicializarBaseDatos();
        try {
            ConexionBD.insertarDatosEjemplo();
        } catch (Exception e) {
            System.out.println("Error al insertar datos de ejemplo: " + e.getMessage());
        }

        FiltroAtletasService filtroService = new FiltroAtletasService();

        // ================== PRUEBAS DE FILTROS ==================

        // Filtro 1: por nombre o cédula contiene "Carlos"
        System.out.println("=== Filtro 1: por nombre o cédula contiene 'Carlos' ===");
        List<Atleta> f1 = filtroService.filtrarAtletas(
                "Carlos",  // nombreOCedula
                null,      // idCategoria
                null,      // idEntrenador
                null,      // estado
                null,      // esFederado
                null,      // sexo
                null,      // fechaDesde
                null       // fechaHasta
        );
        imprimirLista(f1);

        // Filtro 2: Activos y Federados
        System.out.println("\n=== Filtro 2: Activos y Federados ===");
        List<Atleta> f2 = filtroService.filtrarAtletas(
                null,      // nombreOCedula
                null,      // idCategoria
                null,      // idEntrenador
                "Activo",  // estado
                "Si",      // esFederado
                null,      // sexo
                null,      // fechaDesde
                null       // fechaHasta
        );
        imprimirLista(f2);

        // Filtro 3: Categoría 1 + Estado Inactivo
        System.out.println("\n=== Filtro 3: Categoría 1 + Estado Inactivo ===");
        List<Atleta> f3 = filtroService.filtrarAtletas(
                null,      // nombreOCedula
                1,         // idCategoria
                null,      // idEntrenador
                "Inactivo",// estado
                null,      // esFederado
                null,      // sexo
                null,      // fechaDesde
                null       // fechaHasta
        );
        imprimirLista(f3);

        // Filtro 4: Entrenador 2 + No federados
        System.out.println("\n=== Filtro 4: Entrenador 2 + No federados ===");
        List<Atleta> f4 = filtroService.filtrarAtletas(
                null,      // nombreOCedula
                null,      // idCategoria
                2,         // idEntrenador
                null,      // estado
                "No",      // esFederado
                null,      // sexo
                null,      // fechaDesde
                null       // fechaHasta
        );
        imprimirLista(f4);

        // Filtro 5: Búsqueda combinada (nombre contiene 'a', categoría 1, Activo)
        System.out.println("\n=== Filtro 5: búsqueda combinada ===");
        System.out.println("Nombre contiene 'a', categoría 1, estado Activo");
        List<Atleta> f5 = filtroService.filtrarAtletas(
                "a",       // nombreOCedula
                1,         // idCategoria
                null,      // idEntrenador
                "Activo",  // estado
                null,      // esFederado
                null,      // sexo
                null,      // fechaDesde
                null       // fechaHasta
        );
        imprimirLista(f5);

        // Filtro 6: Solo por sexo (Femenino)
        System.out.println("\n=== Filtro 6: Solo sexo = 'F' ===");
        List<Atleta> f6 = filtroService.filtrarAtletas(
                null,      // nombreOCedula
                null,      // idCategoria
                null,      // idEntrenador
                null,      // estado
                null,      // esFederado
                "F",       // sexo
                null,      // fechaDesde
                null       // fechaHasta
        );
        imprimirLista(f6);

        // Filtro 7: Rango de fechas de ingreso + Activos
        System.out.println("\n=== Filtro 7: Activos entre 01/01/2024 y 30/06/2024 ===");
        List<Atleta> f7 = filtroService.filtrarAtletas(
                null,           // nombreOCedula
                null,           // idCategoria
                null,           // idEntrenador
                "Activo",       // estado
                null,           // esFederado
                null,           // sexo
                "01/01/2024",   // fechaDesde
                "30/06/2024"    // fechaHasta
        );
        imprimirLista(f7);
    }

    // ================== Helper para imprimir ==================

    private static void imprimirLista(List<Atleta> lista) {
        if (lista == null || lista.isEmpty()) {
            System.out.println("No hay resultados para mostrar.");
            return;
        }

        System.out.printf("%-4s %-20s %-12s %-10s %-10s %-12s%n",
        "ID", "Nombre", "Cédula", "Estado", "Federado", "F.Ingreso");

        for (Atleta a : lista) {
            System.out.printf("%-4d %-20s %-12s %-10s %-10s %-12s%n",
                    a.getId(),
                    a.getNombre(),
                    a.getCedula(),
                    a.getEstado(),
                    a.getEsFederado(),
                    a.getFechaIngresoAsociacion()
            );
}
        }
    }
