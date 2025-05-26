package com.university.deptmgmt.department_management_backend.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "items_id")
    private Long id;

    @JsonProperty("material_name")
    private String materialName;

    private int quantity;

    private String description;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    public OrderItem() {}

    public OrderItem(String materialName, int quantity, String description, String status) {
        this.materialName = materialName;
        this.quantity = quantity;
        this.description = description;

    }

    // Getters and setters


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public String getMaterialName() { return materialName; }

    public void setMaterialName(String materialName) { this.materialName = materialName; }

    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }


    public Order getOrder() { return order; }

    public void setOrder(Order order) { this.order = order; }
}
