package com.vehicle.servicecenter.service.impl;

import com.vehicle.servicecenter.dto.MechanicWorkloadDto;
import com.vehicle.servicecenter.entity.*;
import com.vehicle.servicecenter.enums.PaymentStatus;
import com.vehicle.servicecenter.repository.*;
import com.vehicle.servicecenter.service.MechanicService;
import com.vehicle.servicecenter.service.ReportService;
import com.vehicle.servicecenter.util.CsvExporter;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final AppointmentRepository appointmentRepository;
    private final ServiceJobRepository serviceJobRepository;
    private final SparePartRepository sparePartRepository;
    private final MechanicService mechanicService;

    public ReportServiceImpl(InvoiceRepository invoiceRepository,
                             PaymentRepository paymentRepository,
                             CustomerRepository customerRepository,
                             VehicleRepository vehicleRepository,
                             AppointmentRepository appointmentRepository,
                             ServiceJobRepository serviceJobRepository,
                             SparePartRepository sparePartRepository,
                             MechanicService mechanicService) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.appointmentRepository = appointmentRepository;
        this.serviceJobRepository = serviceJobRepository;
        this.sparePartRepository = sparePartRepository;
        this.mechanicService = mechanicService;
    }

    private LocalDate[] resolveRange(String period, LocalDate start, LocalDate end) {
        LocalDate today = LocalDate.now();
        if (start != null && end != null) return new LocalDate[]{start, end};
        return switch (period != null ? period.toLowerCase() : "monthly") {
            case "daily" -> new LocalDate[]{today, today};
            case "weekly" -> new LocalDate[]{today.minusDays(6), today};
            case "yearly" -> new LocalDate[]{today.minusDays(364), today};
            default -> new LocalDate[]{today.withDayOfMonth(1), today};
        };
    }

    @Override
    public Map<String, Object> getRevenueReport(String period, LocalDate start, LocalDate end) {
        LocalDate[] range = resolveRange(period, start, end);
        List<Invoice> invoices = invoiceRepository.findByInvoiceDateBetweenOrderByInvoiceDateDesc(range[0], range[1]);
        List<Payment> payments = paymentRepository.findByPaymentDateBetweenOrderByPaymentDateDesc(
                range[0].atStartOfDay(), range[1].atTime(LocalTime.MAX));

        BigDecimal totalBilled = invoices.stream()
                .filter(i -> i.getPaymentStatus() != PaymentStatus.REFUNDED)
                .map(Invoice::getGrandTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCollected = payments.stream()
                .map(p -> p.isRefund() ? p.getAmount().negate() : p.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalGst = invoices.stream()
                .filter(i -> i.getPaymentStatus() != PaymentStatus.REFUNDED)
                .map(Invoice::getGstAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPending = invoices.stream()
                .filter(i -> i.getPaymentStatus() == PaymentStatus.UNPAID || i.getPaymentStatus() == PaymentStatus.PARTIALLY_PAID)
                .map(Invoice::getBalanceDue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("startDate", range[0]);
        map.put("endDate", range[1]);
        map.put("invoices", invoices);
        map.put("payments", payments);
        map.put("totalBilled", totalBilled);
        map.put("totalCollected", totalCollected);
        map.put("totalGst", totalGst);
        map.put("totalPending", totalPending);
        return map;
    }

    @Override
    public List<Customer> getCustomerReport() {
        return customerRepository.findAll();
    }

    @Override
    public List<Vehicle> getVehicleReport() {
        return vehicleRepository.findAll();
    }

    @Override
    public List<Appointment> getAppointmentReport(LocalDate start, LocalDate end) {
        LocalDate[] range = resolveRange("monthly", start, end);
        return appointmentRepository.findByAppointmentDateBetweenOrderByAppointmentDateDesc(range[0], range[1]);
    }

    @Override
    public List<ServiceJob> getServiceCompletionReport(LocalDate start, LocalDate end, Long categoryId) {
        LocalDate[] range = resolveRange("monthly", start, end);
        if (categoryId != null) {
            return serviceJobRepository.findByServiceStartDateBetweenAndServiceCategory_IdOrderByServiceStartDateDesc(range[0], range[1], categoryId);
        }
        return serviceJobRepository.findByServiceStartDateBetweenOrderByServiceStartDateDesc(range[0], range[1]);
    }

    @Override
    public List<MechanicWorkloadDto> getMechanicPerformanceReport() {
        return mechanicService.getMechanicWorkloads();
    }

    @Override
    public List<SparePart> getInventoryReport() {
        return sparePartRepository.findAllByOrderByNameAsc();
    }

    @Override
    public List<Invoice> getPendingPaymentReport() {
        return invoiceRepository.findByPaymentStatusInOrderByInvoiceDateAsc(
                List.of(PaymentStatus.UNPAID, PaymentStatus.PARTIALLY_PAID));
    }

    @Override
    public byte[] exportReportCsv(String reportType, String period, LocalDate start, LocalDate end, Long categoryId) {
        return switch (reportType != null ? reportType.toLowerCase() : "revenue") {
            case "customers" -> CsvExporter.toCsv(
                    List.of("Customer Code", "Full Name", "Email", "Phone", "City", "State", "Registration Date", "Status"),
                    getCustomerReport().stream().map(c -> List.<Object>of(
                            c.getCustomerCode(), c.getUser().getFullName(), c.getUser().getEmail(),
                            c.getUser().getPhone(), nullSafe(c.getCity()), nullSafe(c.getState()),
                            c.getRegistrationDate(), c.getUser().getStatus())).toList()
            );
            case "vehicles" -> CsvExporter.toCsv(
                    List.of("Reg Number", "Owner", "Brand", "Model", "Year", "Type", "Fuel", "Mileage (km)"),
                    getVehicleReport().stream().map(v -> List.<Object>of(
                            v.getRegistrationNumber(), v.getCustomer().getUser().getFullName(), v.getBrand(),
                            v.getModel(), v.getManufacturingYear(), v.getVehicleType(), v.getFuelType(), v.getCurrentMileage())).toList()
            );
            case "appointments" -> CsvExporter.toCsv(
                    List.of("Code", "Customer", "Vehicle", "Category", "Date", "Slot", "Status"),
                    getAppointmentReport(start, end).stream().map(a -> List.<Object>of(
                            a.getAppointmentCode(), a.getCustomer().getUser().getFullName(),
                            a.getVehicle().getRegistrationNumber(), a.getServiceCategory().getName(),
                            a.getAppointmentDate(), a.getTimeSlot(), a.getStatus())).toList()
            );
            case "services" -> CsvExporter.toCsv(
                    List.of("Service Code", "Customer", "Vehicle", "Category", "Mechanic", "Stage", "Start Date", "Completion Date", "Actual Cost"),
                    getServiceCompletionReport(start, end, categoryId).stream().map(j -> List.<Object>of(
                            j.getServiceCode(), j.getCustomer().getUser().getFullName(), j.getVehicle().getRegistrationNumber(),
                            j.getServiceCategory().getName(), j.getAssignedMechanic() != null ? j.getAssignedMechanic().getUser().getFullName() : "Unassigned",
                            j.getCurrentStage(), j.getServiceStartDate(), nullSafe(j.getActualCompletionDate()), j.getActualCost())).toList()
            );
            case "mechanics" -> CsvExporter.toCsv(
                    List.of("Code", "Name", "Specialization", "Experience (yrs)", "Availability", "Total Jobs", "Active Jobs", "Completed Jobs"),
                    getMechanicPerformanceReport().stream().map(m -> List.<Object>of(
                            m.getMechanic().getMechanicCode(), m.getMechanic().getUser().getFullName(),
                            m.getMechanic().getSpecialization(), m.getMechanic().getExperienceYears(),
                            m.getMechanic().getAvailabilityStatus(), m.getTotalJobs(), m.getActiveJobs(), m.getCompletedJobs())).toList()
            );
            case "inventory" -> CsvExporter.toCsv(
                    List.of("Part Code", "Name", "Category", "Manufacturer", "Purchase Price", "Selling Price", "Available Qty", "Min Stock", "Low Stock"),
                    getInventoryReport().stream().map(p -> List.<Object>of(
                            p.getPartCode(), p.getName(), p.getCategory(), nullSafe(p.getManufacturer()),
                            p.getPurchasePrice(), p.getSellingPrice(), p.getAvailableQuantity(), p.getMinStockLevel(), p.isLowStock())).toList()
            );
            case "pending-payments" -> CsvExporter.toCsv(
                    List.of("Invoice #", "Customer", "Vehicle", "Invoice Date", "Due Date", "Grand Total", "Paid", "Balance Due", "Status"),
                    getPendingPaymentReport().stream().map(i -> List.<Object>of(
                            i.getInvoiceNumber(), i.getCustomer().getUser().getFullName(), i.getVehicle().getRegistrationNumber(),
                            i.getInvoiceDate(), nullSafe(i.getDueDate()), i.getGrandTotal(), i.getPaidAmount(), i.getBalanceDue(), i.getPaymentStatus())).toList()
            );
            default -> {
                @SuppressWarnings("unchecked")
                List<Invoice> invoices = (List<Invoice>) getRevenueReport(period, start, end).get("invoices");
                yield CsvExporter.toCsv(
                        List.of("Invoice #", "Date", "Customer", "Vehicle", "Subtotal", "Discount", "Taxable", "GST Rate %", "GST Amt", "Grand Total", "Paid", "Status"),
                        invoices.stream().map(i -> List.<Object>of(
                                i.getInvoiceNumber(), i.getInvoiceDate(), i.getCustomer().getUser().getFullName(),
                                i.getVehicle().getRegistrationNumber(), i.getSubtotal(), i.getDiscount(),
                                i.getTaxableAmount(), i.getGstRate(), i.getGstAmount(), i.getGrandTotal(),
                                i.getPaidAmount(), i.getPaymentStatus())).toList()
                );
            }
        };
    }

    private String nullSafe(Object obj) {
        return obj != null ? obj.toString() : "";
    }
}
