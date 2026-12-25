package com.vehicle.servicecenter.dto;

import com.vehicle.servicecenter.enums.FuelType;
import com.vehicle.servicecenter.enums.VehicleType;
import jakarta.validation.constraints.*;

public class VehicleFormDto {

    private Long id;

    private Long customerId;

    @NotBlank(message = "Registration number is required")
    @Size(max = 30)
    private String registrationNumber;

    @NotBlank(message = "Vehicle brand is required")
    @Size(max = 60)
    private String brand;

    @NotBlank(message = "Vehicle model is required")
    @Size(max = 80)
    private String model;

    @NotNull(message = "Manufacturing year is required")
    @Min(value = 1980, message = "Year must be 1980 or later")
    @Max(value = 2030, message = "Enter a valid manufacturing year")
    private Integer manufacturingYear;

    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;

    @NotNull(message = "Fuel type is required")
    private FuelType fuelType;

    private String color;

    @NotNull(message = "Current mileage is required")
    @Min(value = 0, message = "Mileage cannot be negative")
    private Integer currentMileage = 0;

    private String chassisNumber;

    @Min(value = 1000)
    private Integer serviceIntervalKm = 10000;

    @Min(value = 1)
    private Integer serviceIntervalMonths = 6;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getManufacturingYear() { return manufacturingYear; }
    public void setManufacturingYear(Integer manufacturingYear) { this.manufacturingYear = manufacturingYear; }

    public VehicleType getVehicleType() { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; }

    public FuelType getFuelType() { return fuelType; }
    public void setFuelType(FuelType fuelType) { this.fuelType = fuelType; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public Integer getCurrentMileage() { return currentMileage; }
    public void setCurrentMileage(Integer currentMileage) { this.currentMileage = currentMileage; }

    public String getChassisNumber() { return chassisNumber; }
    public void setChassisNumber(String chassisNumber) { this.chassisNumber = chassisNumber; }

    public Integer getServiceIntervalKm() { return serviceIntervalKm; }
    public void setServiceIntervalKm(Integer serviceIntervalKm) { this.serviceIntervalKm = serviceIntervalKm; }

    public Integer getServiceIntervalMonths() { return serviceIntervalMonths; }
    public void setServiceIntervalMonths(Integer serviceIntervalMonths) { this.serviceIntervalMonths = serviceIntervalMonths; }
}
