package com.university.deptmgmt.department_management_backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "charge")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Charge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String enseignant;

    @Column(name = "nbr_de_groupe_td")
    private int nbr_de_groupe_td;

    @Column(name = "nbr_de_groupe_tp")
    private int nbr_de_groupe_tp;

    @Column(name = "nbr_de_groupe_sortie")
    private int nbr_de_groupe_sortie;

    @Column(name = "totale_heur_td")
    private int totale_heur_td;

    @Column(name = "totale_heur_tp")
    private int totale_heur_tp;

    @Column(name = "totale_heur_sortie")
    private int totale_heur_sortie;

    private String coordinateur;


   @Column(name = "total_Heures")
    private int totalHeures;

    @ManyToOne
    @JoinColumn(name = "module_id")
    private ModuleEntity module;
}
