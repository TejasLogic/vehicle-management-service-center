package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.ServicePart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServicePartRepository extends JpaRepository<ServicePart, Long> {
    List<ServicePart> findByServiceJob_IdOrderByAddedAtAsc(Long serviceJobId);
    Optional<ServicePart> findByServiceJob_IdAndSparePart_Id(Long serviceJobId, Long sparePartId);
    long countBySparePart_Id(Long sparePartId);
}
