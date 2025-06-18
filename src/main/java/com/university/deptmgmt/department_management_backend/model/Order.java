package com.university.deptmgmt.department_management_backend.model;

import jakarta.persistence.*;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    private LocalDate date;

    @Setter
    private String status;

    // One order can have many items
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    // Commentaire
    @Setter
    private String comments;

    public Order() {}

    public Order(LocalDate date, String status, String comments) {
        this.date = date;
        this.status = status;
        this.comments = comments;
    }

    // Getters and setters
    public Long getId() { return id; }

    public LocalDate getDate() { return date; }

    public String getStatus() { return status; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) {
        this.items.clear();
        if (items != null) {
            items.forEach(this::addItem);
        }
    }

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
    }

    // Nouveau getter/setter pour commentaire
    public String getComments() {
        return comments;
    }

}
