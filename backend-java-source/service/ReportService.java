package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.dto.MechanicWorkloadDto;
import com.vehicle.servicecenter.entity.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReportService {
    Map<String, Object> getRevenueReport(String period, LocalDate start, LocalDate end);
    List<Customer> getCustomerReport();
    List<Vehicle> getVehicleReport();
    List<Appointment> getAppointmentReport(LocalDate start, LocalDate end);
    List<ServiceJob> getServiceCompletionReport(LocalDate start, LocalDate end, Long categoryId);
    List<MechanicWorkloadDto> getMechanicPerformanceReport();
    List<SparePart> getInventoryReport();
    List<Invoice> getPendingPaymentReport();
    byte[] exportReportCsv(String reportType, String period, LocalDate start, LocalDate end, Long categoryId);
}
