package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.ServiceReminder;
import com.vehicle.servicecenter.enums.ReminderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface ServiceReminderRepository extends JpaRepository<ServiceReminder, Long> {
    List<ServiceReminder> findByCustomer_IdOrderByNextServiceDateAsc(Long customerId);
    List<ServiceReminder> findByCustomer_IdAndStatusInOrderByNextServiceDateAsc(Long customerId, Collection<ReminderStatus> statuses);
    List<ServiceReminder> findByVehicle_IdAndStatusIn(Long vehicleId, Collection<ReminderStatus> statuses);
    List<ServiceReminder> findByNextServiceDateLessThanEqualAndStatusIn(LocalDate date, Collection<ReminderStatus> statuses);
    List<ServiceReminder> findAllByOrderByNextServiceDateAsc();
    long countByCustomer_IdAndStatusIn(Long customerId, Collection<ReminderStatus> statuses);
}
