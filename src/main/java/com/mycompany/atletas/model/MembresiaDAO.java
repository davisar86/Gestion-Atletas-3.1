/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.atletas.model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Admin
 */
public class MembresiaDAO {

    // =====================================================
    // INSERTAR NUEVA MEMBRESIA
    // =====================================================
    public boolean insertar(Membresia m) {

        String sql = """
            INSERT INTO membresias (
                id_atleta,
                fecha_inicio,
                fecha_fin,
                estado
            ) VALUES (?, ?, ?, ?);
        """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, m.getIdAtleta());
            ps.setString(2, m.getFechaInicio());
            ps.setString(3, m.getFechaFin());
            ps.setString(4, m.getEstado());

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Error al insertar membresia: " + e.getMessage());
            return false;
        }
    }

    // =====================================================
    // ACTUALIZAR MEMBRESIA (cerrar)
    // =====================================================
    public boolean actualizar(Membresia m) {

        String sql = """
            UPDATE membresias
            SET fecha_fin = ?, estado = ?
            WHERE id_membresia = ?;
        """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getFechaFin());
            ps.setString(2, m.getEstado());
            ps.setInt(3, m.getIdMembresia());

            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar membresia: " + e.getMessage());
            return false;
        }
    }

    // =====================================================
    // BUSCAR POR ID
    // =====================================================
    public Membresia buscarPorId(int id) {

        String sql = """
            SELECT id_membresia, id_atleta, fecha_inicio, fecha_fin, estado
            FROM membresias
            WHERE id_membresia = ?;
        """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Membresia(
                        rs.getInt("id_membresia"),
                        rs.getInt("id_atleta"),
                        rs.getString("fecha_inicio"),
                        rs.getString("fecha_fin"),
                        rs.getString("estado")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar membresia: " + e.getMessage());
        }

        return null;
    }

    // =====================================================
    // OBTENER MEMBRESIA ACTIVA POR ATLETA
    // =====================================================
    public Membresia obtenerMembresiaActiva(int idAtleta) {

        String sql = """
            SELECT id_membresia, id_atleta, fecha_inicio, fecha_fin, estado
            FROM membresias
            WHERE id_atleta = ? AND estado = 'Activa'
            LIMIT 1;
        """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idAtleta);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Membresia(
                        rs.getInt("id_membresia"),
                        rs.getInt("id_atleta"),
                        rs.getString("fecha_inicio"),
                        rs.getString("fecha_fin"),
                        rs.getString("estado")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener membresia activa: " + e.getMessage());
        }

        return null;
    }

    // =====================================================
    // LISTAR TODAS (opcional)
    // =====================================================
    public List<Membresia> listarTodas() {

        List<Membresia> lista = new ArrayList<>();

        String sql = """
            SELECT id_membresia, id_atleta, fecha_inicio, fecha_fin, estado
            FROM membresias;
        """;

        try (Connection conn = ConexionBD.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new Membresia(
                        rs.getInt("id_membresia"),
                        rs.getInt("id_atleta"),
                        rs.getString("fecha_inicio"),
                        rs.getString("fecha_fin"),
                        rs.getString("estado")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar membresias: " + e.getMessage());
        }

        return lista;
    }
}