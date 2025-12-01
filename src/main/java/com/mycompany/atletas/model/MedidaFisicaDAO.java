package com.mycompany.atletas.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedidaFisicaDAO {

    public boolean insertar(MedidaFisica m) {
        String sql = """
            INSERT INTO medidas_atleta (
                id_atleta, fecha_medicion, estatura_cm, peso_kg, 
                envergadura_cm, salto_pasivo_cm, salto_activo_cm, distancia_bloqueo_cm
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?);
        """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, m.getIdAtleta());
            ps.setString(2, m.getFechaMedicion());
            ps.setDouble(3, m.getEstaturaCm());
            ps.setDouble(4, m.getPesoKg());
            ps.setDouble(5, m.getEnvergaduraCm());
            ps.setDouble(6, m.getSaltoPasivoCm());
            ps.setDouble(7, m.getSaltoActivoCm());
            ps.setDouble(8, m.getDistanciaBloqueoCm());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            System.out.println("Error al insertar medida: " + ex.getMessage());
            return false;
        }
    }

    public List<MedidaFisica> listarPorAtleta(int idAtleta) {
        List<MedidaFisica> lista = new ArrayList<>();
        String sql = "SELECT * FROM medidas_atleta WHERE id_atleta = ? ORDER BY fecha_medicion DESC";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idAtleta);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new MedidaFisica(
                    rs.getInt("id_medicion"),
                    rs.getInt("id_atleta"),
                    rs.getString("fecha_medicion"),
                    rs.getDouble("estatura_cm"),
                    rs.getDouble("peso_kg"),
                    rs.getDouble("envergadura_cm"),
                    rs.getDouble("salto_pasivo_cm"),
                    rs.getDouble("salto_activo_cm"),
                    rs.getDouble("distancia_bloqueo_cm")
                ));
            }
        } catch (SQLException ex) {
            System.out.println("Error al listar medidas: " + ex.getMessage());
        }
        return lista;
    }
}