package com.university.deptmgmt.department_management_backend.dto;


import lombok.Data;

@Data
public class PasswordChangeRequest {
    private String currentPassword;
    private String newPassword;
}