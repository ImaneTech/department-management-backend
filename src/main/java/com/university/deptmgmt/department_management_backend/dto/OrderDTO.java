package com.university.deptmgmt.department_management_backend.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object for Order.
 */
public class OrderDTO {

    private Long id;
    private LocalDate date;
    private String status;
    private List<OrderItemDTO> items = new ArrayList<>();
    private List<OrderCommentDTO> comments = new ArrayList<>();

    public OrderDTO() {}

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    public List<OrderItemDTO> getItems() {
        return items;
    }
    public void setItems(List<OrderItemDTO> items) {
        this.items = items;
    }

    public List<OrderCommentDTO> getComments() {
        return comments;
    }
    public void setComments(List<OrderCommentDTO> comments) {
        this.comments = comments;
    }
}
