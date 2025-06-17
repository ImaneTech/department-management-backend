package com.university.deptmgmt.department_management_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Table(name="Enseignant")
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnseignantEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEnseignent;


    @Column(name = "NOM")
    private  String nom;

    @Column(name = "PRENOM")
    private  String prenom;

    @Column(name = "TEL")
    private String telephone;

    @Column(name = "EMAIL")
    private  String email;

    @Column(name = "DATE_NAISSANCE")
    private Date  dateNaissance;

    @Column(name = "ADRESSE")
    private  String adresse;


    @Enumerated(EnumType.STRING)
    @Column(name = "SEXE")
    private Sexe sexe;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUT")
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public Date getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(Date dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getIdEnseignent() {
        return idEnseignent;
    }

    public void setIdEnseignent(Long idEnseignent) {
        this.idEnseignent = idEnseignent;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public Sexe getSexe() {
        return sexe;
    }

    public void setSexe(Sexe sexe) {
        this.sexe = sexe;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
}
