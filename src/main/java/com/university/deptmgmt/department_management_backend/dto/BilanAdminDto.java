package com.university.deptmgmt.department_management_backend.dto;

public class BilanAdminDto {
    private String nomEnseignant;
    private String semestre;
    private String programmeFiliere;
    private Long totalHeures;

    public BilanAdminDto() {
    }

    public BilanAdminDto(String nomEnseignant, String semestre, String programmeFiliere,Long totalHeures) {
        this.nomEnseignant = nomEnseignant;
        this.semestre = semestre;
        this.programmeFiliere = programmeFiliere;
        this.totalHeures = totalHeures;
    }

    public String getNomEnseignant() {
        return nomEnseignant;
    }

    public void setNomEnseignant(String nomEnseignant) {
        this.nomEnseignant = nomEnseignant;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public String getProgrammeFiliere() {
        return programmeFiliere;
    }

    public void setProgrammeFiliere(String programmeFiliere) {
        this.programmeFiliere = programmeFiliere;
    }

    public Long getTotalHeures() {
        return totalHeures;
    }

    public void setTotalHeures(Long totalHeures) {
        this.totalHeures = totalHeures;
    }
}
