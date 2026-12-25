package com.vehicle.servicecenter.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InvoiceFormDto {

    @NotNull(message = "Service job is required")
    private Long serviceJobId;

    @NotNull(message = "Labor charges are required")
    @DecimalMin(value = "0.0")
    private BigDecimal laborCharges = BigDecimal.ZERO;

    @DecimalMin(value = "0.0")
    private BigDecimal additionalCharges = BigDecimal.ZERO;

    @DecimalMin(value = "0.0")
    private BigDecimal discount = BigDecimal.ZERO;

    @NotNull(message = "GST rate is required")
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "50.0")
    private BigDecimal gstRate = new BigDecimal("18.00");

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate = LocalDate.now().plusDays(7);

    private String customerGstin;
    private String notes;

    public Long getServiceJobId() { return serviceJobId; }
    public void setServiceJobId(Long serviceJobId) { this.serviceJobId = serviceJobId; }

    public BigDecimal getLaborCharges() { return laborCharges; }
    public void setLaborCharges(BigDecimal laborCharges) { this.laborCharges = laborCharges; }

    public BigDecimal getAdditionalCharges() { return additionalCharges; }
    public void setAdditionalCharges(BigDecimal additionalCharges) { this.additionalCharges = additionalCharges; }

    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) { this.discount = discount; }

    public BigDecimal getGstRate() { return gstRate; }
    public void setGstRate(BigDecimal gstRate) { this.gstRate = gstRate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public String getCustomerGstin() { return customerGstin; }
    public void setCustomerGstin(String customerGstin) { this.customerGstin = customerGstin; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
