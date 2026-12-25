package com.vehicle.servicecenter.dto;

import com.vehicle.servicecenter.enums.ServiceStage;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class ServiceStageUpdateDto {

    @NotNull(message = "Please select a stage")
    private ServiceStage stage;

    private String notes;
    private String inspectionDetails;
    private String repairDetails;

    @DecimalMin(value = "0.0")
    private BigDecimal laborCost;

    public ServiceStage getStage() { return stage; }
    public void setStage(ServiceStage stage) { this.stage = stage; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getInspectionDetails() { return inspectionDetails; }
    public void setInspectionDetails(String inspectionDetails) { this.inspectionDetails = inspectionDetails; }

    public String getRepairDetails() { return repairDetails; }
    public void setRepairDetails(String repairDetails) { this.repairDetails = repairDetails; }

    public BigDecimal getLaborCost() { return laborCost; }
    public void setLaborCost(BigDecimal laborCost) { this.laborCost = laborCost; }
}
