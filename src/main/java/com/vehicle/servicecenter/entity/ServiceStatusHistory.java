package com.vehicle.servicecenter.entity;

import com.vehicle.servicecenter.enums.ServiceStage;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "service_status_history",
        indexes = {
                @Index(name = "idx_status_history_job", columnList = "service_job_id"),
                @Index(name = "idx_status_history_time", columnList = "changed_at")
        })
public class ServiceStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_job_id", nullable = false, foreignKey = @ForeignKey(name = "fk_status_history_job"))
    private ServiceJob serviceJob;

    @Enumerated(EnumType.STRING)
    @Column(name = "stage", nullable = false, length = 35)
    private ServiceStage stage;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "updated_by_user_id", foreignKey = @ForeignKey(name = "fk_status_history_user"))
    private User updatedBy;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt = LocalDateTime.now();

    public ServiceStatusHistory() {}

    public ServiceStatusHistory(ServiceJob serviceJob, ServiceStage stage, String notes, User updatedBy) {
        this.serviceJob = serviceJob;
        this.stage = stage;
        this.notes = notes;
        this.updatedBy = updatedBy;
        this.changedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ServiceJob getServiceJob() { return serviceJob; }
    public void setServiceJob(ServiceJob serviceJob) { this.serviceJob = serviceJob; }

    public ServiceStage getStage() { return stage; }
    public void setStage(ServiceStage stage) { this.stage = stage; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public User getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(User updatedBy) { this.updatedBy = updatedBy; }

    public LocalDateTime getChangedAt() { return changedAt; }
    public void setChangedAt(LocalDateTime changedAt) { this.changedAt = changedAt; }
}
