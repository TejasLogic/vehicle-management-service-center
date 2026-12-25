package com.vehicle.servicecenter.entity;

import com.vehicle.servicecenter.enums.ServiceStage;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "service_jobs",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_service_jobs_code", columnNames = "service_code"),
                @UniqueConstraint(name = "uk_service_jobs_appointment", columnNames = "appointment_id")
        },
        indexes = {
                @Index(name = "idx_service_jobs_stage", columnList = "current_stage"),
                @Index(name = "idx_service_jobs_customer", columnList = "customer_id"),
                @Index(name = "idx_service_jobs_vehicle", columnList = "vehicle_id"),
                @Index(name = "idx_service_jobs_mechanic", columnList = "mechanic_id"),
                @Index(name = "idx_service_jobs_start_date", columnList = "service_start_date")
        })
public class ServiceJob extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "service_code", nullable = false, length = 30)
    private String serviceCode;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "appointment_id", foreignKey = @ForeignKey(name = "fk_service_jobs_appointment"))
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_service_jobs_customer"))
    private Customer customer;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false, foreignKey = @ForeignKey(name = "fk_service_jobs_vehicle"))
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "mechanic_id", foreignKey = @ForeignKey(name = "fk_service_jobs_mechanic"))
    private Mechanic assignedMechanic;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "service_category_id", nullable = false, foreignKey = @ForeignKey(name = "fk_service_jobs_category"))
    private ServiceCategory serviceCategory;

    @Column(name = "problem_description", nullable = false, columnDefinition = "TEXT")
    private String problemDescription;

    @Column(name = "inspection_details", columnDefinition = "TEXT")
    private String inspectionDetails;

    @Column(name = "repair_details", columnDefinition = "TEXT")
    private String repairDetails;

    @Column(name = "estimated_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedCost = BigDecimal.ZERO;

    @Column(name = "labor_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal laborCost = BigDecimal.ZERO;

    @Column(name = "actual_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal actualCost = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_stage", nullable = false, length = 35)
    private ServiceStage currentStage = ServiceStage.VEHICLE_RECEIVED;

    @Column(name = "odometer_reading")
    private Integer odometerReading;

    @Column(name = "service_start_date", nullable = false)
    private LocalDate serviceStartDate = LocalDate.now();

    @Column(name = "expected_completion_date")
    private LocalDate expectedCompletionDate;

    @Column(name = "actual_completion_date")
    private LocalDate actualCompletionDate;

    @OneToMany(mappedBy = "serviceJob", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("changedAt ASC")
    private List<ServiceStatusHistory> statusHistory = new ArrayList<>();

    @OneToMany(mappedBy = "serviceJob", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ServicePart> serviceParts = new ArrayList<>();

    public ServiceJob() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getServiceCode() { return serviceCode; }
    public void setServiceCode(String serviceCode) { this.serviceCode = serviceCode; }

    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public Mechanic getAssignedMechanic() { return assignedMechanic; }
    public void setAssignedMechanic(Mechanic assignedMechanic) { this.assignedMechanic = assignedMechanic; }

    public ServiceCategory getServiceCategory() { return serviceCategory; }
    public void setServiceCategory(ServiceCategory serviceCategory) { this.serviceCategory = serviceCategory; }

    public String getProblemDescription() { return problemDescription; }
    public void setProblemDescription(String problemDescription) { this.problemDescription = problemDescription; }

    public String getInspectionDetails() { return inspectionDetails; }
    public void setInspectionDetails(String inspectionDetails) { this.inspectionDetails = inspectionDetails; }

    public String getRepairDetails() { return repairDetails; }
    public void setRepairDetails(String repairDetails) { this.repairDetails = repairDetails; }

    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(BigDecimal estimatedCost) { this.estimatedCost = estimatedCost; }

    public BigDecimal getLaborCost() { return laborCost; }
    public void setLaborCost(BigDecimal laborCost) { this.laborCost = laborCost; }

    public BigDecimal getActualCost() { return actualCost; }
    public void setActualCost(BigDecimal actualCost) { this.actualCost = actualCost; }

    public ServiceStage getCurrentStage() { return currentStage; }
    public void setCurrentStage(ServiceStage currentStage) { this.currentStage = currentStage; }

    public Integer getOdometerReading() { return odometerReading; }
    public void setOdometerReading(Integer odometerReading) { this.odometerReading = odometerReading; }

    public LocalDate getServiceStartDate() { return serviceStartDate; }
    public void setServiceStartDate(LocalDate serviceStartDate) { this.serviceStartDate = serviceStartDate; }

    public LocalDate getExpectedCompletionDate() { return expectedCompletionDate; }
    public void setExpectedCompletionDate(LocalDate expectedCompletionDate) { this.expectedCompletionDate = expectedCompletionDate; }

    public LocalDate getActualCompletionDate() { return actualCompletionDate; }
    public void setActualCompletionDate(LocalDate actualCompletionDate) { this.actualCompletionDate = actualCompletionDate; }

    public List<ServiceStatusHistory> getStatusHistory() { return statusHistory; }
    public void setStatusHistory(List<ServiceStatusHistory> statusHistory) { this.statusHistory = statusHistory; }

    public List<ServicePart> getServiceParts() { return serviceParts; }
    public void setServiceParts(List<ServicePart> serviceParts) { this.serviceParts = serviceParts; }
}
