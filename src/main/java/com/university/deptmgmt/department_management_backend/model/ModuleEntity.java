package com.university.deptmgmt.department_management_backend.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Module")
@Data
@Builder
@AllArgsConstructor

@NoArgsConstructor
public class ModuleEntity {
    @Id
    @Column(name ="modul_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idModule;

    @Column(name = "intitule")
    private  String  intitule;


    @Column(name = "nbr_heur_total")
    private Integer heuresTotales;

    @Column(name = "heuresCours")
    private Integer heuresCours;

    @Column(name = "nbr_heur_TD")
    private Integer heuresTD;

    @Column(name = "nbr_heur_TP")
    private Integer heuresTP;

    @Column(name = "Nbr_heur_SORTIE")
   // private Integer Nbr_heur_SORTIE;
    @JsonProperty("Nbr_heur_SORTIE") // permet de lier le JSON venant du frontend
    private Integer nbrHeurSortie;

    @Column(name = "SEMESTRE")
    private  String semestre;

    @Column(name = "AvecSortie")

    private boolean avecSortie;


}
