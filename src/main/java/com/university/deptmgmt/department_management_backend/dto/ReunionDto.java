package com.university.deptmgmt.department_management_backend.dto;


import java.util.List;

public class ReunionDto {
    private String sujet;
    private String date;
    private String heure;
    private String lieu;
    private String description;
    private boolean envoyerEmail;
    private String categorie;
    private List<EnseignantIdDto> enseignants;

    // Getters et setters

    public String getSujet() { return sujet; }
    public void setSujet(String sujet) { this.sujet = sujet; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getHeure() { return heure; }
    public void setHeure(String heure) { this.heure = heure; }

    public String getLieu() { return lieu; }
    public void setLieu(String lieu) { this.lieu = lieu; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isEnvoyerEmail() { return envoyerEmail; }
    public void setEnvoyerEmail(boolean envoyerEmail) { this.envoyerEmail = envoyerEmail; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public List<EnseignantIdDto> getEnseignants() { return enseignants; }
    public void setEnseignants(List<EnseignantIdDto> enseignants) { this.enseignants = enseignants; }
}
