package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.dto.DashboardStatsDto;
import com.vehicle.servicecenter.entity.Appointment;
import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.entity.Invoice;
import com.vehicle.servicecenter.entity.ServiceJob;

import java.util.List;

public interface DashboardService {
    DashboardStatsDto getAdminStats();
    List<Customer> getRecentCustomers();
    List<Appointment> getRecentAppointments();
    List<ServiceJob> getReadyForDeliveryServices();
    List<ServiceJob> getLatestCompletedServices();
    List<Invoice> getRecentInvoices();
}
