package com.university.deptmgmt.department_management_backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bilan_admin")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BilanAdmin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String parcours;
    private String filiere;

    private double totalHeuresCours;
    private double totalHeuresTd;
    private double totalHeuresTp;
    private double totalHeuresSortie;
    private double totalHeuresPfe;

    private double totalGeneral;

    private String anneeAcademique;
}
