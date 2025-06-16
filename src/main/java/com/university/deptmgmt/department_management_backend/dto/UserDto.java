package com.university.deptmgmt.department_management_backend.dto;

public class UserDto {
    private String fullName;
    private String email;
    private String departement;

    public UserDto() {
    }

    public UserDto(String fullName, String email, String departement) {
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

    public String getDepartement() {
        return departement;
    }
    public void setDepartement(String departement) {
        this.departement = departement;
    }


}
