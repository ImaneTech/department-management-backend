package com.university.deptmgmt.department_management_backend.dto;

public class UserDto {
    private String fullName;
    private String email;
    private Long departement;

    public UserDto() {
    }

    public UserDto(String fullName, String email, Long departement) {
        this.fullName = fullName;
        this.email = email;
        this.departement = departement;
    }

    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public Long getDepartement() {
        return departement;
    }
    public void setDepartement(Long departement) {
        this.departement = departement;
    }
}

