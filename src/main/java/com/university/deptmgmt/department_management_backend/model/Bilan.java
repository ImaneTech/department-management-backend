package com.university.deptmgmt.department_management_backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bilan")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bilan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long enseignantId;
    private String enseignantNom;

    private String parcours;
    private String filiere;

    private double heuresCours;
    private double heuresTd;
    private double heuresTp;
    private double heuresSortie;
    private double heuresPfe;

    private double sousTotal;

    private String anneeAcademique;
}
