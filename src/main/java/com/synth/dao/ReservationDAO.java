package com.synth.dao;

import com.synth.model.Reservation;
import com.synth.util.ConnexionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class ReservationDAO {
	
	
           public void creerReservation(Reservation r) throws Exception {
        	   
        	   String sqlStatut = "SELECT statut FROM terrains WHERE id = ?";
        	   
               String sqlCheck = "SELECT COUNT(*) FROM reservations WHERE id_terrain = ? AND date_res= ? " +
                                 "AND statut != 'ANNULEE' AND (heure_debut < ? AND heure_fin > ?)";
               
               String sqlInsert = "INSERT INTO reservations (id_utilisateur, id_terrain, date_res,heure_debut, heure_fin, montant_total, statut) " +
                                  "VALUES (?, ?, ?, ?, ?, ?, 'CONFIRMEE')";
               
               
               Connection conn = null;
                try {
                   conn = ConnexionDB.getConnection();
                   conn.setAutoCommit(false);
                   
                   try (PreparedStatement psStatut = conn.prepareStatement(sqlStatut)) {
                       psStatut.setInt(1, r.getIdTerrain());
                       try (ResultSet rs = psStatut.executeQuery()) {
                           if (!rs.next() || !"DISPONIBLE".equals(rs.getString("statut"))) {
                               throw new Exception("Ce terrain n'est pas disponible à la réservation.");
                           }
                       }
                   }
                   
                   try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                         psCheck.setInt(1, r.getIdTerrain());
                         psCheck.setDate(2, r.getDateRes());
                         psCheck.setTime(3, r.getHeureFin());
                         psCheck.setTime(4, r.getHeureDebut());
                         
                         try (ResultSet rs = psCheck.executeQuery()) {
                             if (rs.next() && rs.getInt(1) > 0) {
                                 throw new Exception("Ce créneau est déjà réservé sur ce terrain.");
                                 }
                             }
                    }
                   
                   try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {
                       psInsert.setInt(1, r.getIdUtilisateur());
                       psInsert.setInt(2, r.getIdTerrain());
                       psInsert.setDate(3, r.getDateRes());
                       psInsert.setTime(4, r.getHeureDebut());
                       psInsert.setTime(5, r.getHeureFin());
                       psInsert.setDouble(6, r.getMontantTotal());
                       psInsert.executeUpdate();
                       }
                   
                   
                   conn.commit();
                   } catch (Exception e) {
                       if (conn != null) conn.rollback();
                       throw e;
                       } 
                     finally {
                           if (conn != null) {
                               conn.setAutoCommit(true);
                               conn.close();
                               }
                           }
                    }
           
           
           
        public List<Reservation> listerReservations(Integer idUtilisateur) throws SQLException {
            List<Reservation> liste = new ArrayList<>();
            
            String sql = "SELECT r.*, u.nom AS nom_client, t.nom AS nom_terrain " +
                          "FROM reservations r " +
                          "JOIN utilisateurs u ON r.id_utilisateur = u.id " +
                          "JOIN terrains t ON r.id_terrain = t.id " +
                          (idUtilisateur != null ? "WHERE r.id_utilisateur = ? " : "") +
                          "ORDER BY r.date_res DESC, r.heure_debut ASC";
            
            
            try (Connection conn = ConnexionDB.getConnection();PreparedStatement ps = conn.prepareStatement(sql)) {
                if (idUtilisateur != null) ps.setInt(1, idUtilisateur);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Reservation r = new Reservation();
                        r.setId(rs.getInt("id"));
                        r.setIdUtilisateur(rs.getInt("id_utilisateur"));
                        r.setIdTerrain(rs.getInt("id_terrain"));
                        r.setNomClient(rs.getString("nom_client"));
                        r.setNomTerrain(rs.getString("nom_terrain"));
                        r.setDateRes(rs.getDate("date_res"));
                        r.setHeureDebut(rs.getTime("heure_debut"));
                        r.setHeureFin(rs.getTime("heure_fin"));
                        r.setMontantTotal(rs.getDouble("montant_total"));
                        r.setStatut(rs.getString("statut"));
                        liste.add(r);
                        }
                    }
                }
            return liste;
            }
        
        
        
        public void annuler(int idReservation) throws SQLException {
            String sql = "UPDATE reservations SET statut = 'ANNULEE' WHERE id = ?";
            
            try (Connection conn = ConnexionDB.getConnection();PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idReservation);
                ps.executeUpdate();
                }
            }
}