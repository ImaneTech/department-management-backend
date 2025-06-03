package com.university.deptmgmt.department_management_backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "charge_horaire")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Charge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "programme")
    private String programme;

    @Column(name = "session")
    private String session;

    @Column(name = "semester")
    private String semester;

    @ManyToOne
    @JoinColumn(name = "filiere_id")
    private FiliereEntity filiere;

    @Column(name = "enseignant_id", nullable = false)
    private Long enseignantId;

    @Column(name = "nbr_de_groupe_td")
    private int nbrDeGroupeTd;

    @Column(name = "nbr_de_groupe_tp")
    private int nbrDeGroupeTp;

    @Column(name = "nbr_de_groupe_sortie")
    private int nbrDeGroupeSortie;

    @Column(name = "totale_heur_td")
    private int totaleHeurTd;

    @Column(name = "totale_heur_tp")
    private int totaleHeurTp;

    @Column(name = "totale_heur_sortie")
    private int totaleHeurSortie;

    @Column(name = "totale_heur_cm")
    private int totaleHeurCm;

    @Column(name = "coordinateur_id")
    private Long coordinateurId;

    @Column(name = "total_heures")
    private int totalHeures;

    @ManyToOne
    @JoinColumn(name = "module_id")
    private ModuleEntity module;
}
