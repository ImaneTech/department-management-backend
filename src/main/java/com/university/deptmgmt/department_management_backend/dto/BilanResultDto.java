package com.university.deptmgmt.department_management_backend.dto;


public interface BilanResultDto {
    Long getEnseignantId();
    String getEnseignantNom();
    String getCle(); // parcours_filiere
    Double getHeuresCours();
    Double getHeuresTd();
    Double getHeuresTp();
    Double getHeuresSortie();
    Double getHeuresPfe();
    Double getSousTotal();
}
