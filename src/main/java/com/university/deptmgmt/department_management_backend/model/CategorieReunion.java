package com.university.deptmgmt.department_management_backend.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum CategorieReunion {
    INTERNE,
    EXTERNE;
    @JsonCreator
    public static CategorieReunion fromString(String value) {
        return switch (value.toUpperCase()) {
            case "REUNIONCREE" -> INTERNE;
            case "REUNIONINVITE" -> EXTERNE;
            case "INTERNE" -> INTERNE;
            case "EXTERNE" -> EXTERNE;
            default -> throw new IllegalArgumentException("Valeur inconnue pour CategorieReunion: " + value);
        };
    }
}