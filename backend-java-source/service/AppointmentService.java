package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.dto.AppointmentFormDto;
import com.vehicle.servicecenter.entity.Appointment;
import com.vehicle.servicecenter.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {
    List<String> getAvailableTimeSlots();
    Page<Appointment> searchAppointments(String search, AppointmentStatus status, LocalDate date, Long customerId, Pageable pageable);
    List<Appointment> findByDate(LocalDate date);
    Appointment findById(Long id);
    Appointment bookAppointment(AppointmentFormDto dto, Long enforcedCustomerId);
    Appointment approveAppointment(Long id, Long mechanicId, String remarks);
    Appointment rejectAppointment(Long id, String remarks);
    Appointment rescheduleAppointment(Long id, LocalDate newDate, String newSlot, String remarks);
    Appointment cancelAppointment(Long id, Long enforcedCustomerId);
    Appointment assignMechanic(Long id, Long mechanicId);
}
