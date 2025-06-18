package com.university.deptmgmt.department_management_backend.dto;

import lombok.Data;

@Data
public class BilanAdminDto {
    private String nomEnseignant;
    private String semestre;
    private String programmeFiliere;
    private Double totalHeures;
    private Long departementId;
    private String departementNom;
    private Integer annee;
}
