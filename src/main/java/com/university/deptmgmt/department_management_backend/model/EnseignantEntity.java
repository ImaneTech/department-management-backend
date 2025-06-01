package com.university.deptmgmt.department_management_backend.model;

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
    private  Long telephone;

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

}
