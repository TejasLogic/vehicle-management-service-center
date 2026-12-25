package com.vehicle.servicecenter.entity;

import com.vehicle.servicecenter.enums.ReminderStatus;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "service_reminders",
        indexes = {
                @Index(name = "idx_reminders_customer", columnList = "customer_id"),
                @Index(name = "idx_reminders_vehicle", columnList = "vehicle_id"),
                @Index(name = "idx_reminders_due_date", columnList = "next_service_date"),
                @Index(name = "idx_reminders_status", columnList = "status")
        })
public class ServiceReminder extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_reminders_customer"))
    private Customer customer;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false, foreignKey = @ForeignKey(name = "fk_reminders_vehicle"))
    private Vehicle vehicle;

    @Column(name = "last_service_date")
    private LocalDate lastServiceDate;

    @Column(name = "next_service_date", nullable = false)
    private LocalDate nextServiceDate;

    @Column(name = "recommended_mileage")
    private Integer recommendedMileage;

    @Column(name = "interval_months")
    private Integer intervalMonths = 6;

    @Column(name = "interval_km")
    private Integer intervalKm = 10000;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "message", length = 500)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReminderStatus status = ReminderStatus.UPCOMING;

    public ServiceReminder() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public LocalDate getLastServiceDate() { return lastServiceDate; }
    public void setLastServiceDate(LocalDate lastServiceDate) { this.lastServiceDate = lastServiceDate; }

    public LocalDate getNextServiceDate() { return nextServiceDate; }
    public void setNextServiceDate(LocalDate nextServiceDate) { this.nextServiceDate = nextServiceDate; }

    public Integer getRecommendedMileage() { return recommendedMileage; }
    public void setRecommendedMileage(Integer recommendedMileage) { this.recommendedMileage = recommendedMileage; }

    public Integer getIntervalMonths() { return intervalMonths; }
    public void setIntervalMonths(Integer intervalMonths) { this.intervalMonths = intervalMonths; }

    public Integer getIntervalKm() { return intervalKm; }
    public void setIntervalKm(Integer intervalKm) { this.intervalKm = intervalKm; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public ReminderStatus getStatus() { return status; }
    public void setStatus(ReminderStatus status) { this.status = status; }
}
