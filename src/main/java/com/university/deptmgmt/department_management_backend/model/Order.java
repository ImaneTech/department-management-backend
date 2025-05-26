package com.university.deptmgmt.department_management_backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;


    private LocalDate date;

    private String status;

    // One order can have many items
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();


    public Order() {}

    public Order(LocalDate date, String status) {
        this.date = date;
        this.status = status;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }



    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) {
        this.items.clear();
        if (items != null) {
            items.forEach(this::addItem);
        }
    }


    // Helper methods to maintain bidirectional relationship
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
    }
    @ElementCollection
    @CollectionTable(name = "order_comments", joinColumns = @JoinColumn(name = "order_id"))
    private List<OrderComment> comments = new ArrayList<>();

    public List<OrderComment> getComments() { return comments; }

    public void setComments(List<OrderComment> comments) {
        this.comments.clear();
        if (comments != null) {
            this.comments.addAll(comments);
        }
    }

    public void addComment(OrderComment comment) {
        comments.add(comment);
    }

    public void removeComment(OrderComment comment) {
        comments.remove(comment);
    }

}
