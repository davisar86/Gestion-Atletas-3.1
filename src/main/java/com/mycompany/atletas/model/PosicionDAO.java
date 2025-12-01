package com.mycompany.atletas.model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PosicionDAO {

    public List<Posicion> listarTodas() {
        List<Posicion> lista = new ArrayList<>();
        String sql = "SELECT * FROM posiciones ORDER BY nombre_posicion";

        try (Connection conn = ConexionBD.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new Posicion(
                    rs.getInt("id_posicion"),
                    rs.getString("nombre_posicion")
                ));
            }
        } catch (SQLException ex) {
             System.out.println("Error listar posiciones: " + ex.getMessage());
        }
        return lista;
    }

    public List<Posicion> listarPorAtleta(int idAtleta) {
        List<Posicion> lista = new ArrayList<>();
        String sql = """
            SELECT p.* FROM posiciones p
            JOIN atleta_posicion ap ON p.id_posicion = ap.id_posicion
            WHERE ap.id_atleta = ?
        """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idAtleta);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new Posicion(
                    rs.getInt("id_posicion"),
                    rs.getString("nombre_posicion")
                ));
            }
        } catch (SQLException ex) {
             System.out.println("Error listar posiciones atleta: " + ex.getMessage());
        }
        return lista;
    }

    // Asigna una posición (sin duplicar)
    public boolean asignarPosicion(int idAtleta, int idPosicion) {
        String sql = "INSERT OR IGNORE INTO atleta_posicion (id_atleta, id_posicion) VALUES (?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAtleta);
            ps.setInt(2, idPosicion);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            return false;
        }
    }
    
    // Elimina una posición específica
    public boolean eliminarPosicionAtleta(int idAtleta, int idPosicion) {
        String sql = "DELETE FROM atleta_posicion WHERE id_atleta = ? AND id_posicion = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAtleta);
            ps.setInt(2, idPosicion);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            return false;
        }
    }
}