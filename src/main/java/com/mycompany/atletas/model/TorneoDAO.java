package com.mycompany.atletas.model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TorneoDAO {

    // --- CRUD BÁSICO ---

    public boolean insertar(Torneo t) {
        String sql = "INSERT INTO torneos (nombre_torneo, es_nacional, anio) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getNombreTorneo());
            ps.setString(2, t.getEsNacional());
            ps.setInt(3, t.getAnio());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.out.println("Error insertar torneo: " + ex.getMessage());
            return false;
        }
    }

    public boolean actualizar(Torneo t) {
        String sql = "UPDATE torneos SET nombre_torneo=?, es_nacional=?, anio=? WHERE id_torneo=?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getNombreTorneo());
            ps.setString(2, t.getEsNacional());
            ps.setInt(3, t.getAnio());
            ps.setInt(4, t.getIdTorneo());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            return false;
        }
    }

    public boolean eliminar(int id) {
        // Primero borramos participaciones para no dejar huérfanos (integridad referencial manual si no hay cascade)
        eliminarParticipacionesDeTorneo(id);
        
        String sql = "DELETE FROM torneos WHERE id_torneo=?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            return false;
        }
    }
    
    private void eliminarParticipacionesDeTorneo(int idTorneo) {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM participacion_torneo WHERE id_torneo=?")) {
            ps.setInt(1, idTorneo);
            ps.executeUpdate();
        } catch (Exception e) {}
    }

    public Torneo buscarPorId(int id) {
        String sql = "SELECT * FROM torneos WHERE id_torneo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Torneo(
                    rs.getInt("id_torneo"),
                    rs.getString("nombre_torneo"),
                    rs.getString("es_nacional"),
                    rs.getInt("anio")
                );
            }
        } catch (SQLException ex) { }
        return null;
    }

    public List<Torneo> listarTodos() {
        List<Torneo> lista = new ArrayList<>();
        String sql = "SELECT * FROM torneos ORDER BY anio DESC, nombre_torneo ASC";
        try (Connection conn = ConexionBD.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Torneo(
                    rs.getInt("id_torneo"),
                    rs.getString("nombre_torneo"),
                    rs.getString("es_nacional"),
                    rs.getInt("anio")
                ));
            }
        } catch (SQLException ex) { }
        return lista;
    }

    // --- MÉTODOS DE PARTICIPACIÓN (Para la ficha del atleta) ---

    public List<Torneo> listarPorAtleta(int idAtleta) {
        List<Torneo> lista = new ArrayList<>();
        String sql = """
            SELECT t.* FROM torneos t
            JOIN participacion_torneo pt ON t.id_torneo = pt.id_torneo
            WHERE pt.id_atleta = ?
            ORDER BY t.anio DESC;
        """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAtleta);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Torneo(
                    rs.getInt("id_torneo"),
                    rs.getString("nombre_torneo"),
                    rs.getString("es_nacional"),
                    rs.getInt("anio")
                ));
            }
        } catch (SQLException ex) { }
        return lista;
    }

    public boolean agregarParticipacion(int idAtleta, int idTorneo) {
        String sql = "INSERT OR IGNORE INTO participacion_torneo (id_atleta, id_torneo) VALUES (?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAtleta);
            ps.setInt(2, idTorneo);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { return false; }
    }

    public boolean eliminarParticipacion(int idAtleta, int idTorneo) {
        String sql = "DELETE FROM participacion_torneo WHERE id_atleta = ? AND id_torneo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAtleta);
            ps.setInt(2, idTorneo);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { return false; }
    }
}