package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.dto.MechanicFormDto;
import com.vehicle.servicecenter.dto.MechanicWorkloadDto;
import com.vehicle.servicecenter.entity.Mechanic;
import com.vehicle.servicecenter.enums.AccountStatus;
import com.vehicle.servicecenter.enums.AvailabilityStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MechanicService {
    Page<Mechanic> searchMechanics(String search, AccountStatus status, Pageable pageable);
    List<Mechanic> findActiveMechanics();
    List<MechanicWorkloadDto> getMechanicWorkloads();
    Mechanic findById(Long id);
    Mechanic createMechanic(MechanicFormDto dto);
    Mechanic updateMechanic(Long id, MechanicFormDto dto);
    void updateStatus(Long id, AccountStatus status);
    void updateAvailability(Long id, AvailabilityStatus availability);
    void deleteMechanic(Long id);
}
