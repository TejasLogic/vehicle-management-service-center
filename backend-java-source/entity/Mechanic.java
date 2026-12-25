package com.vehicle.servicecenter.entity;

import com.vehicle.servicecenter.enums.AvailabilityStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "mechanics",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_mechanics_user", columnNames = "user_id"),
                @UniqueConstraint(name = "uk_mechanics_code", columnNames = "mechanic_code")
        },
        indexes = {
                @Index(name = "idx_mechanics_availability", columnList = "availability_status"),
                @Index(name = "idx_mechanics_specialization", columnList = "specialization")
        })
public class Mechanic extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "mechanic_code", nullable = false, length = 30)
    private String mechanicCode;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_mechanics_user"))
    private User user;

    @Column(name = "address", length = 300)
    private String address;

    @Column(name = "specialization", nullable = false, length = 100)
    private String specialization;

    @Column(name = "experience_years", nullable = false)
    private Integer experienceYears = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false, length = 20)
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.AVAILABLE;

    @Column(name = "salary", precision = 12, scale = 2)
    private BigDecimal salary = BigDecimal.ZERO;

    @Column(name = "joining_date", nullable = false)
    private LocalDate joiningDate = LocalDate.now();

    public Mechanic() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMechanicCode() { return mechanicCode; }
    public void setMechanicCode(String mechanicCode) { this.mechanicCode = mechanicCode; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }

    public AvailabilityStatus getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(AvailabilityStatus availabilityStatus) { this.availabilityStatus = availabilityStatus; }

    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }

    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }
}
