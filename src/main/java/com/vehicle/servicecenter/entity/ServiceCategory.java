package com.vehicle.servicecenter.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "service_categories",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_service_categories_name", columnNames = "name")
        })
public class ServiceCategory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 300)
    private String description;

    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice = BigDecimal.ZERO;

    @Column(name = "estimated_hours", precision = 5, scale = 2)
    private BigDecimal estimatedHours = new BigDecimal("2.0");

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public ServiceCategory() {}

    public ServiceCategory(String name, String description, BigDecimal basePrice, BigDecimal estimatedHours) {
        this.name = name;
        this.description = description;
        this.basePrice = basePrice;
        this.estimatedHours = estimatedHours;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }

    public BigDecimal getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(BigDecimal estimatedHours) { this.estimatedHours = estimatedHours; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
