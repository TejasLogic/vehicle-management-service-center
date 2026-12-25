package com.vehicle.servicecenter.service.impl;

import com.vehicle.servicecenter.dto.VehicleFormDto;
import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.entity.Vehicle;
import com.vehicle.servicecenter.exception.BusinessException;
import com.vehicle.servicecenter.exception.DuplicateResourceException;
import com.vehicle.servicecenter.exception.ResourceNotFoundException;
import com.vehicle.servicecenter.repository.AppointmentRepository;
import com.vehicle.servicecenter.repository.CustomerRepository;
import com.vehicle.servicecenter.repository.ServiceJobRepository;
import com.vehicle.servicecenter.repository.VehicleRepository;
import com.vehicle.servicecenter.service.VehicleService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final AppointmentRepository appointmentRepository;
    private final ServiceJobRepository serviceJobRepository;

    public VehicleServiceImpl(VehicleRepository vehicleRepository,
                              CustomerRepository customerRepository,
                              AppointmentRepository appointmentRepository,
                              ServiceJobRepository serviceJobRepository) {
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
        this.appointmentRepository = appointmentRepository;
        this.serviceJobRepository = serviceJobRepository;
    }

    @Override
    public Page<Vehicle> searchVehicles(String search, Long customerId, Pageable pageable) {
        return vehicleRepository.searchVehicles(search, customerId, pageable);
    }

    @Override
    public List<Vehicle> findByCustomerId(Long customerId) {
        return vehicleRepository.findByCustomer_IdOrderByCreatedAtDesc(customerId);
    }

    @Override
    public List<Vehicle> findAll() {
        return vehicleRepository.findAll();
    }

    @Override
    public Vehicle findById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));
    }

    private String normalizeRegNo(String regNo) {
        return regNo.trim().toUpperCase().replaceAll("\\s+", "");
    }

    @Override
    @Transactional
    public Vehicle createVehicle(VehicleFormDto dto, Long enforcedCustomerId) {
        String regNo = normalizeRegNo(dto.getRegistrationNumber());
        if (vehicleRepository.existsByRegistrationNumberIgnoreCase(regNo)) {
            throw new DuplicateResourceException("A vehicle with registration number " + regNo + " is already registered.");
        }

        Long targetCustomerId = enforcedCustomerId != null ? enforcedCustomerId : dto.getCustomerId();
        if (targetCustomerId == null) {
            throw new BusinessException("Customer owner must be selected for the vehicle.");
        }
        Customer owner = customerRepository.findById(targetCustomerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + targetCustomerId));

        Vehicle v = new Vehicle();
        v.setCustomer(owner);
        v.setRegistrationNumber(regNo);
        mapFields(dto, v);
        return vehicleRepository.save(v);
    }

    @Override
    @Transactional
    public Vehicle updateVehicle(Long id, VehicleFormDto dto, Long enforcedCustomerId) {
        Vehicle v = findById(id);
        if (enforcedCustomerId != null && !v.getCustomer().getId().equals(enforcedCustomerId)) {
            throw new AccessDeniedException("You can only edit your own vehicles.");
        }
        String regNo = normalizeRegNo(dto.getRegistrationNumber());
        if (vehicleRepository.existsByRegistrationNumberIgnoreCaseAndIdNot(regNo, id)) {
            throw new DuplicateResourceException("Registration number " + regNo + " is already assigned to another vehicle.");
        }
        if (enforcedCustomerId == null && dto.getCustomerId() != null && !dto.getCustomerId().equals(v.getCustomer().getId())) {
            Customer owner = customerRepository.findById(dto.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
            v.setCustomer(owner);
        }
        v.setRegistrationNumber(regNo);
        mapFields(dto, v);
        return vehicleRepository.save(v);
    }

    private void mapFields(VehicleFormDto dto, Vehicle v) {
        v.setBrand(dto.getBrand().trim());
        v.setModel(dto.getModel().trim());
        v.setManufacturingYear(dto.getManufacturingYear());
        v.setVehicleType(dto.getVehicleType());
        v.setFuelType(dto.getFuelType());
        v.setColor(dto.getColor() != null ? dto.getColor().trim() : null);
        v.setCurrentMileage(dto.getCurrentMileage() != null ? dto.getCurrentMileage() : 0);
        v.setChassisNumber(dto.getChassisNumber() != null ? dto.getChassisNumber().trim().toUpperCase() : null);
        v.setServiceIntervalKm(dto.getServiceIntervalKm() != null ? dto.getServiceIntervalKm() : 10000);
        v.setServiceIntervalMonths(dto.getServiceIntervalMonths() != null ? dto.getServiceIntervalMonths() : 6);
    }

    @Override
    @Transactional
    public void deleteVehicle(Long id, Long enforcedCustomerId) {
        Vehicle v = findById(id);
        if (enforcedCustomerId != null && !v.getCustomer().getId().equals(enforcedCustomerId)) {
            throw new AccessDeniedException("You can only delete your own vehicles.");
        }
        if (appointmentRepository.countByVehicle_Id(id) > 0 || serviceJobRepository.countByVehicle_Id(id) > 0) {
            throw new BusinessException("Cannot delete vehicle that has appointments or service records.");
        }
        vehicleRepository.delete(v);
    }
}
