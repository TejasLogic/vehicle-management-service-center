package com.vehicle.servicecenter.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_parts",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_service_parts_job_part", columnNames = {"service_job_id", "spare_part_id"})
        },
        indexes = {
                @Index(name = "idx_service_parts_job", columnList = "service_job_id"),
                @Index(name = "idx_service_parts_part", columnList = "spare_part_id")
        })
public class ServicePart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_job_id", nullable = false, foreignKey = @ForeignKey(name = "fk_service_parts_job"))
    private ServiceJob serviceJob;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "spare_part_id", nullable = false, foreignKey = @ForeignKey(name = "fk_service_parts_part"))
    private SparePart sparePart;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "stock_deducted", nullable = false)
    private boolean stockDeducted = true;

    @Column(name = "added_at", nullable = false)
    private LocalDateTime addedAt = LocalDateTime.now();

    public ServicePart() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ServiceJob getServiceJob() { return serviceJob; }
    public void setServiceJob(ServiceJob serviceJob) { this.serviceJob = serviceJob; }

    public SparePart getSparePart() { return sparePart; }
    public void setSparePart(SparePart sparePart) { this.sparePart = sparePart; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public boolean isStockDeducted() { return stockDeducted; }
    public void setStockDeducted(boolean stockDeducted) { this.stockDeducted = stockDeducted; }

    public LocalDateTime getAddedAt() { return addedAt; }
    public void setAddedAt(LocalDateTime addedAt) { this.addedAt = addedAt; }
}
