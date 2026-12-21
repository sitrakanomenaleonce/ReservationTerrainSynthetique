package com.synth.model;

import java.sql.Date;
import java.sql.Time;


public class Reservation {
         private int id;
         private int idUtilisateur;
         private int idTerrain;
         private String nomClient;
         private String nomTerrain;
         private Date dateRes;
         private Time heureDebut;
         private Time heureFin;
         private double montantTotal;
         private String statut;
         
         
     public Reservation() {}
     public int getId() { return id; }
     public void setId(int id) { this.id = id; }
     public int getIdUtilisateur() { return idUtilisateur; }
     public void setIdUtilisateur(int idUtilisateur) { this.idUtilisateur = idUtilisateur; }
     public int getIdTerrain() { return idTerrain; }
     public void setIdTerrain(int idTerrain) { this.idTerrain = idTerrain; }
     public String getNomClient() { return nomClient; }
     public void setNomClient(String nomClient) { this.nomClient = nomClient; }
     public String getNomTerrain() { return nomTerrain; }
     
       
      public void setNomTerrain(String nomTerrain) { this.nomTerrain = nomTerrain; }
      public Date getDateRes() { return dateRes; }
      public void setDateRes(Date dateRes) { this.dateRes = dateRes; }
      public Time getHeureDebut() { return heureDebut; }
      public void setHeureDebut(Time heureDebut) { this.heureDebut = heureDebut; }
      public Time getHeureFin() { return heureFin; }
      public void setHeureFin(Time heureFin) { this.heureFin = heureFin; }
      public double getMontantTotal() { return montantTotal; }
      public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }
      public String getStatut() { return statut; }
      public void setStatut(String statut) { this.statut = statut; }
      
      
}