package com.vehicle.servicecenter.entity;

import com.vehicle.servicecenter.enums.FuelType;
import com.vehicle.servicecenter.enums.VehicleType;
import jakarta.persistence.*;

@Entity
@Table(name = "vehicles",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_vehicles_reg_no", columnNames = "registration_number")
        },
        indexes = {
                @Index(name = "idx_vehicles_customer", columnList = "customer_id"),
                @Index(name = "idx_vehicles_reg_no", columnList = "registration_number")
        })
public class Vehicle extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_vehicles_customer"))
    private Customer customer;

    @Column(name = "registration_number", nullable = false, length = 30)
    private String registrationNumber;

    @Column(name = "brand", nullable = false, length = 60)
    private String brand;

    @Column(name = "model", nullable = false, length = 80)
    private String model;

    @Column(name = "manufacturing_year", nullable = false)
    private Integer manufacturingYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 30)
    private VehicleType vehicleType;

    @Enumerated(EnumType.STRING)
    @Column(name = "fuel_type", nullable = false, length = 20)
    private FuelType fuelType;

    @Column(name = "color", length = 40)
    private String color;

    @Column(name = "current_mileage", nullable = false)
    private Integer currentMileage = 0;

    @Column(name = "chassis_number", length = 60)
    private String chassisNumber;

    @Column(name = "service_interval_km")
    private Integer serviceIntervalKm = 10000;

    @Column(name = "service_interval_months")
    private Integer serviceIntervalMonths = 6;

    public Vehicle() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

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

    public String getDisplayName() {
        return brand + " " + model + " (" + registrationNumber + ")";
    }
}
