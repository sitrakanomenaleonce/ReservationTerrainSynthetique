package com.synth.dao;

import com.synth.model.Terrain;
import com.synth.util.ConnexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TerrainDAO {

    // Lister tous les terrains (pour l'Admin)
    public List<Terrain> listerTous() throws SQLException {
        List<Terrain> liste = new ArrayList<>();
        String sql = "SELECT * FROM terrains ORDER BY id DESC";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(mapResultSet(rs));
            }
        }
        return liste;
    }

    // Lister uniquement les terrains disponibles (pour les Clients)
    public List<Terrain> listerDisponibles() throws SQLException {
        List<Terrain> liste = new ArrayList<>();
        String sql = "SELECT * FROM terrains WHERE statut = 'DISPONIBLE' ORDER BY nom ASC";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(mapResultSet(rs));
            }
        }
        return liste;
    }

    // Récupérer un terrain par son ID
    public Terrain trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM terrains WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    // Ajouter un terrain avec photo et statut
    public void ajouter(Terrain t) throws SQLException {
        String sql = "INSERT INTO terrains (nom, format_jeu, tarif_horaire, photo, statut) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getNom());
            ps.setString(2, t.getFormatJeu());
            ps.setDouble(3, t.getTarifHoraire());
            ps.setString(4, (t.getPhoto() != null && !t.getPhoto().isEmpty()) ? t.getPhoto() : "default-terrain.jpg");
            ps.setString(5, (t.getStatut() != null) ? t.getStatut() : "DISPONIBLE");
            ps.executeUpdate();
        }
    }

    // Modifier un terrain
    public void modifier(Terrain t) throws SQLException {
        String sql = "UPDATE terrains SET nom = ?, format_jeu = ?, tarif_horaire = ?, photo = ?, statut = ? WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getNom());
            ps.setString(2, t.getFormatJeu());
            ps.setDouble(3, t.getTarifHoraire());
            ps.setString(4, t.getPhoto());
            ps.setString(5, t.getStatut());
            ps.setInt(6, t.getId());
            ps.executeUpdate();
        }
    }

    // Supprimer un terrain
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM terrains WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Méthode utilitaire pour convertir une ligne SQL en objet Terrain
    private Terrain mapResultSet(ResultSet rs) throws SQLException {
        Terrain t = new Terrain();
        t.setId(rs.getInt("id"));
        t.setNom(rs.getString("nom"));
        t.setFormatJeu(rs.getString("format_jeu"));
        t.setTarifHoraire(rs.getDouble("tarif_horaire"));
        t.setPhoto(rs.getString("photo"));
        t.setStatut(rs.getString("statut"));
        return t;
    }
}
