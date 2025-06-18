package com.university.deptmgmt.department_management_backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "filiere")
public class FiliereEntity {

    @Id
    @Column(name = "filiere_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer capacite;

    private String code;

    private String cycle;

    @Column(name = "date_creation")
    private LocalDate dateCreation;

    private String departement;

    private String description;

    private String etat;

    @Column(name = "niveau_admission")
    private String niveauAdmission;

    private String nom;

    @Column(name = "nombre_semestre")
    private Integer nombreSemestre;

    private String responsable;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getCapacite() {
        return capacite;
    }

    public void setCapacite(Integer capacite) {
        this.capacite = capacite;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCycle() {
        return cycle;
    }

    public void setCycle(String cycle) {
        this.cycle = cycle;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEtat() {
        return etat;
    }

    public void setEtat(String etat) {
        this.etat = etat;
    }

    public String getNiveauAdmission() {
        return niveauAdmission;
    }

    public void setNiveauAdmission(String niveauAdmission) {
        this.niveauAdmission = niveauAdmission;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Integer getNombreSemestre() {
        return nombreSemestre;
    }

    public void setNombreSemestre(Integer nombreSemestre) {
        this.nombreSemestre = nombreSemestre;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }
}
