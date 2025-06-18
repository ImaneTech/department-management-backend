package com.university.deptmgmt.department_management_backend.dto;

import lombok.Data;

@Data
public class BilanResultDto {
    private Long enseignantId;
    private String enseignantNom;
    private String cle;
    private Double heuresCours;
    private Double heuresTd;
    private Double heuresTp;
    private Double heuresSortie;
    private Double sousTotal;
    private Long departementId;
    private String departementNom;
    private Integer annee;
}
