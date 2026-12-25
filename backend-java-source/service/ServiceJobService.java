package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.dto.ServiceJobFormDto;
import com.vehicle.servicecenter.dto.ServiceStageUpdateDto;
import com.vehicle.servicecenter.dto.TrackingResponseDto;
import com.vehicle.servicecenter.entity.ServiceJob;
import com.vehicle.servicecenter.enums.ServiceStage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface ServiceJobService {
    Page<ServiceJob> searchJobs(String search, ServiceStage stage, Long customerId, Long mechanicId, Pageable pageable);
    ServiceJob findById(Long id);
    ServiceJob findByServiceCode(String serviceCode);
    List<ServiceJob> findByVehicleId(Long vehicleId);
    ServiceJob createJob(ServiceJobFormDto dto);
    ServiceJob createJobFromAppointment(Long appointmentId, Long mechanicId, BigDecimal estimatedCost);
    ServiceJob assignMechanic(Long jobId, Long mechanicId);
    ServiceJob updateStage(Long jobId, ServiceStageUpdateDto dto);
    ServiceJob addPartToJob(Long jobId, Long sparePartId, int quantity);
    ServiceJob removePartFromJob(Long jobId, Long servicePartId);
    TrackingResponseDto buildTrackingResponse(String serviceCode);
    BigDecimal calculatePartsTotal(Long jobId);
    void recalculateJobCost(ServiceJob job);
}
