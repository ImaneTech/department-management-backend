package com.university.deptmgmt.department_management_backend.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Embeddable;
import java.time.LocalDateTime;
import java.util.Objects;

@Embeddable
public class OrderComment {

    @JsonProperty("text")
    private String text;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    public OrderComment() {
        // Required by JPA
    }

    public OrderComment(String text, LocalDateTime createdAt) {
        this.text = text;
        this.createdAt = createdAt;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        OrderComment that = (OrderComment) o;
        return Objects.equals(text, that.text) &&
                Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(text, createdAt);
    }

    @Override
    public String toString() {
        return "OrderComment{" +
                "text='" + text + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
