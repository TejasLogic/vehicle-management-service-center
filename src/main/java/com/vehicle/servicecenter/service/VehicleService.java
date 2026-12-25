package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.dto.VehicleFormDto;
import com.vehicle.servicecenter.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VehicleService {
    Page<Vehicle> searchVehicles(String search, Long customerId, Pageable pageable);
    List<Vehicle> findByCustomerId(Long customerId);
    List<Vehicle> findAll();
    Vehicle findById(Long id);
    Vehicle createVehicle(VehicleFormDto dto, Long enforcedCustomerId);
    Vehicle updateVehicle(Long id, VehicleFormDto dto, Long enforcedCustomerId);
    void deleteVehicle(Long id, Long enforcedCustomerId);
}
