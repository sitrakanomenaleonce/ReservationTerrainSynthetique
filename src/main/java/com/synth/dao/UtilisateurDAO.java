package com.synth.dao;

import com.synth.model.Utilisateur;
import com.synth.util.ConnexionDB;
import java.sql.*;

 public class UtilisateurDAO {
   public Utilisateur authentifier(String email, String motDePasse) throws SQLException {
        String sql = "SELECT * FROM utilisateurs WHERE email = ? AND mot_de_passe = ?";
        try (Connection conn = ConnexionDB.getConnection();PreparedStatement ps = conn.prepareStatement(sql)) {
              ps.setString(1, email);
              ps.setString(2, motDePasse);
              try (ResultSet rs = ps.executeQuery()) {
                   if (rs.next()) {
                       Utilisateur u = new Utilisateur();
                       u.setId(rs.getInt("id"));
                       u.setNom(rs.getString("nom"));
                       u.setEmail(rs.getString("email"));
                       u.setTelephone(rs.getString("telephone"));
                       u.setRole(rs.getString("role"));
                       return u;
                     }
                 }
             }
             return null;
   }
   

     public void inscrire(Utilisateur u) throws SQLException {
        String sql = "INSERT INTO utilisateurs (nom, email, mot_de_passe, telephone, role) VALUES (?, ?, ?, ?, 'CLIENT')";
           try (Connection conn = ConnexionDB.getConnection();PreparedStatement ps = conn.prepareStatement(sql)) {
               ps.setString(1, u.getNom());
               ps.setString(2, u.getEmail());
               ps.setString(3, u.getMotDePasse());
               ps.setString(4, u.getTelephone());
               ps.executeUpdate();
              }
         }
     }