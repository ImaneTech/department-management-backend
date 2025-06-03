package com.university.deptmgmt.department_management_backend.dto;

public class UserResponse {
    private String email;
    private String firstName;
    private String lastName;
    private Long departmentId;

    // Constructor
    public UserResponse(String email, String firstName, String lastName, Long departmentId) {
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.departmentId = departmentId;
    }

    // Getters
    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Long getDepartmentId() {
        return departmentId;
    }
}
