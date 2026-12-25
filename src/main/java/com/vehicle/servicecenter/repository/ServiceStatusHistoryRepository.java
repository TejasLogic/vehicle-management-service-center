package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.ServiceStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceStatusHistoryRepository extends JpaRepository<ServiceStatusHistory, Long> {
    List<ServiceStatusHistory> findByServiceJob_IdOrderByChangedAtAsc(Long serviceJobId);
}
