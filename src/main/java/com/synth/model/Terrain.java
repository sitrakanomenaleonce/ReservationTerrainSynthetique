package com.synth.model;

public class Terrain {
    private int id;
    private String nom;
    private String formatJeu;
    private double tarifHoraire;
    private String photo;
    private String statut; // 'DISPONIBLE', 'MAINTENANCE', 'INDISPONIBLE'

    public Terrain() {}

    public Terrain(int id, String nom, String formatJeu, double tarifHoraire, String photo, String statut) {
        this.id = id;
        this.nom = nom;
        this.formatJeu = formatJeu;
        this.tarifHoraire = tarifHoraire;
        this.photo = photo;
        this.statut = statut;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getFormatJeu() { return formatJeu; }
    public void setFormatJeu(String formatJeu) { this.formatJeu = formatJeu; }

    public double getTarifHoraire() { return tarifHoraire; }
    public void setTarifHoraire(double tarifHoraire) { this.tarifHoraire = tarifHoraire; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
