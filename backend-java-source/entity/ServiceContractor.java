package com.vehicle.servicecenter.entity;

import com.vehicle.servicecenter.enums.AvailabilityStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "service_contractors", indexes = {
        @Index(name = "idx_contractors_specialty", columnList = "specialty"),
        @Index(name = "idx_contractors_city", columnList = "city")
})
public class ServiceContractor extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_name", nullable = false, length = 140)
    private String companyName;

    @Column(name = "contact_person", nullable = false, length = 120)
    private String contactPerson;

    @Column(name = "specialty", nullable = false, length = 100)
    private String specialty;

    @Column(name = "phone", nullable = false, length = 25)
    private String phone;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "city", nullable = false, length = 80)
    private String city;

    @Column(name = "experience_years", nullable = false)
    private Integer experienceYears = 1;

    @Column(name = "rating", precision = 3, scale = 1)
    private BigDecimal rating = new BigDecimal("4.5");

    @Column(name = "completed_jobs", nullable = false)
    private Integer completedJobs = 0;

    @Column(name = "rate_note", length = 100)
    private String rateNote;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false, length = 20)
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.AVAILABLE;

    @Column(name = "verified", nullable = false)
    private boolean verified = true;

    public ServiceContractor() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }

    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }

    public Integer getCompletedJobs() { return completedJobs; }
    public void setCompletedJobs(Integer completedJobs) { this.completedJobs = completedJobs; }

    public String getRateNote() { return rateNote; }
    public void setRateNote(String rateNote) { this.rateNote = rateNote; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public AvailabilityStatus getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(AvailabilityStatus availabilityStatus) { this.availabilityStatus = availabilityStatus; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
}
