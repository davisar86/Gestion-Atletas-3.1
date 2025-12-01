/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.controller;

import com.mycompany.atletas.model.ConexionBD;
import com.mycompany.atletas.model.Entrenador;
import com.mycompany.atletas.model.EntrenadorService;

import java.util.List;

/**
 *
 * @author Admin
 */
public class EntrenadorControllerPruebas {

    public static void main(String[] args) {

        // 1) Inicializar base de datos y datos de ejemplo
        ConexionBD.inicializarBaseDatos();
        ConexionBD.insertarDatosEjemplo();

        EntrenadorService service = new EntrenadorService();

        System.out.println();
        System.out.println("========== PRUEBAS DEL MODULO ENTRENADOR ==========");
        System.out.println();

        // PRUEBA 1: listar entrenadores existentes
        probarListarEntrenadores(service);

        // PRUEBA 2: crear un entrenador valido
        probarCrearEntrenadorValido(service);

        // PRUEBA 3: intentar crear entrenador invalido (telefono y correo malos)
        probarCrearEntrenadorInvalido(service);

        // PRUEBA 4: actualizar datos de un entrenador existente
        probarActualizarEntrenador(service, 1);

        // PRUEBA 5: eliminar un entrenador
        probarEliminarEntrenador(service, 2);

        System.out.println();
        System.out.println("========== FIN PRUEBAS ENTRENADOR ==========");
        System.out.println();
    }

    // ----------------------------------------------------
    // PRUEBA 1: LISTAR
    // ----------------------------------------------------
    private static void probarListarEntrenadores(EntrenadorService service) {
        System.out.println("---- PRUEBA 1: ENTRENADORES REGISTRADOS ----");

        List<Entrenador> lista = service.listarTodos();
        if (lista.isEmpty()) {
            System.out.println("No hay entrenadores registrados.");
        } else {
            for (Entrenador e : lista) {
                System.out.println("- " + e);
            }
        }
        System.out.println();
    }

    // ----------------------------------------------------
    // PRUEBA 2: CREAR ENTRENADOR VALIDO
    // ----------------------------------------------------
    private static void probarCrearEntrenadorValido(EntrenadorService service) {
        System.out.println("---- PRUEBA 2: CREAR ENTRENADOR VALIDO ----");

        String error = service.crearEntrenador(
                "Pedro Sanchez Mora",      // nombre
                "88881234",                // telefono valido CR
                "pedro.sanchez@correo.com",// correo valido
                "L-9999",                  // licencia federacion
                "Juvenil"                  // categoria licencia
        );

        if (error == null) {
            System.out.println("Entrenador creado correctamente.");
        } else {
            System.out.println("Error al crear entrenador: " + error);
        }

        System.out.println();
        System.out.println("Lista de entrenadores despues de crear:");
        probarListarEntrenadores(service);
    }

    // ----------------------------------------------------
    // PRUEBA 3: CREAR ENTRENADOR INVALIDO
    // ----------------------------------------------------
    private static void probarCrearEntrenadorInvalido(EntrenadorService service) {
        System.out.println("---- PRUEBA 3: CREAR ENTRENADOR INVALIDO ----");

        // telefono y correo malos a proposito
        String error = service.crearEntrenador(
                "Entrenador Invalido",
                "123",                 // telefono incorrecto
                "correo-malo",         // correo incorrecto
                "",                    // licencia vacia
                "Infantil"
        );

        if (error == null) {
            System.out.println("ERROR: no deberia haberse creado este entrenador.");
        } else {
            System.out.println("Mensaje de validacion recibido correctamente:");
            System.out.println("-> " + error);
        }

        System.out.println();
    }

    // ----------------------------------------------------
    // PRUEBA 4: ACTUALIZAR ENTRENADOR
    // ----------------------------------------------------
    private static void probarActualizarEntrenador(EntrenadorService service, int idEntrenador) {
        System.out.println("---- PRUEBA 4: ACTUALIZAR ENTRENADOR ----");

        Entrenador existente = service.buscarPorId(idEntrenador);
        if (existente == null) {
            System.out.println("No existe un entrenador con id " + idEntrenador);
            System.out.println();
            return;
        }

        System.out.println("Entrenador original:");
        System.out.println(existente);

        String error = service.actualizarEntrenador(
                existente,
                existente.getNombre() + " (actualizado)",
                existente.getTelefono(),
                existente.getCorreo(),
                existente.getLicenciaFederacion(),
                existente.getCategoriaLicencia()
        );

        if (error == null) {
            System.out.println("Entrenador actualizado correctamente.");
        } else {
            System.out.println("Error al actualizar entrenador: " + error);
        }

        System.out.println();
        System.out.println("Entrenador despues de actualizar:");
        Entrenador actualizado = service.buscarPorId(idEntrenador);
        System.out.println(actualizado);
        System.out.println();
    }

    // ----------------------------------------------------
    // PRUEBA 5: ELIMINAR ENTRENADOR
    // ----------------------------------------------------
    private static void probarEliminarEntrenador(EntrenadorService service, int idEntrenador) {
        System.out.println("---- PRUEBA 5: ELIMINAR ENTRENADOR ----");

        Entrenador existente = service.buscarPorId(idEntrenador);
        if (existente == null) {
            System.out.println("No existe un entrenador con id " + idEntrenador + " para eliminar.");
            System.out.println();
            return;
        }

        System.out.println("Entrenador a eliminar:");
        System.out.println(existente);

        boolean ok = service.eliminar(idEntrenador);
        System.out.println("Eliminacion exitosa? " + ok);

        System.out.println();
        System.out.println("Lista de entrenadores despues de eliminar:");
        probarListarEntrenadores(service);
    }
}