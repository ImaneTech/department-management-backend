package com.university.deptmgmt.department_management_backend.dto;

import java.time.LocalDateTime;

public class OrderCommentDTO {
    private String text;
    private LocalDateTime createdAt;

    public OrderCommentDTO() {}

    public OrderCommentDTO(String text, LocalDateTime createdAt) {
        this.text = text;
        this.createdAt = createdAt;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
