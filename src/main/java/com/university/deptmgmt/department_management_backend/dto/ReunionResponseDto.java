package com.university.deptmgmt.department_management_backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReunionResponseDto {
    private Long id;
    private String sujet;
    private String date;
    private String heure;
    private String lieu;
    private String description;
    private boolean envoyerEmail;
    private String categorie;
    private String etat;

    // Champs supplémentaires pour éviter LazyInitializationException
    private String nomDepartement;
    private String nomChefDepartement;
}
