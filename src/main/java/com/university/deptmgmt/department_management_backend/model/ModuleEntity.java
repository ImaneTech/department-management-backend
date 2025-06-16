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

   // @Column(name = "Nbr_heur_SORTIE")
   // private Integer Nbr_heur_SORTIE;
   // @JsonProperty("Nbr_heur_SORTIE") // permet de lier le JSON venant du frontend


    @Column(name = "NbrheurSortie")
    @JsonProperty("NbrheurSortie")

    private Integer nbrHeurSortie;

    @Column(name = "SEMESTRE")
    private  String semestre;

    @Column(name = "AvecSortie")

    private boolean avecSortie;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "filiere_id", nullable = false)
    private FiliereEntity filiere;

    public FiliereEntity getFiliere() {
        return filiere;
    }

    public void setFiliere(FiliereEntity filiere) {
        this.filiere = filiere;
    }


    public boolean isAvecSortie() {
        return avecSortie;
    }

    public void setAvecSortie(boolean avecSortie) {
        this.avecSortie = avecSortie;
    }

    public Integer getHeuresCours() {
        return heuresCours;
    }

    public void setHeuresCours(Integer heuresCours) {
        this.heuresCours = heuresCours;
    }

    public Integer getHeuresTD() {
        return heuresTD;
    }

    public void setHeuresTD(Integer heuresTD) {
        this.heuresTD = heuresTD;
    }

    public Integer getHeuresTotales() {
        return heuresTotales;
    }

    public void setHeuresTotales(Integer heuresTotales) {
        this.heuresTotales = heuresTotales;
    }

    public Integer getHeuresTP() {
        return heuresTP;
    }

    public void setHeuresTP(Integer heuresTP) {
        this.heuresTP = heuresTP;
    }

    public Long getIdModule() {
        return idModule;
    }

    public void setIdModule(Long idModule) {
        this.idModule = idModule;
    }

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public Integer getNbrHeurSortie() {
        return nbrHeurSortie;
    }

    public void setNbrHeurSortie(Integer nbrHeurSortie) {
        this.nbrHeurSortie = nbrHeurSortie;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }


}


