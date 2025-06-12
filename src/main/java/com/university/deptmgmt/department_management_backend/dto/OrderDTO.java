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
    private String comments; // <-- Nouveau type : String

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

    public String getComment() {
        return comments;
    }
    public void setComment(String comments) {
        this.comments = comments;
    }


}
