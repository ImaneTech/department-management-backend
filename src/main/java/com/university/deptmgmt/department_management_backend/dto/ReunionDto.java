package com.university.deptmgmt.department_management_backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReunionDto {
    private String sujet;
    private String date;
    private String heure;
    private String lieu;
    private String description;
    private boolean envoyerEmail;
    private String categorie;
    private List<EnseignantIdDto> enseignants;

}
