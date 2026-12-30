package com.vehicle.servicecenter.service.impl;

import com.vehicle.servicecenter.dto.DashboardStatsDto;
import com.vehicle.servicecenter.entity.Appointment;
import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.entity.Invoice;
import com.vehicle.servicecenter.entity.ServiceJob;
import com.vehicle.servicecenter.enums.AppointmentStatus;
import com.vehicle.servicecenter.enums.ServiceStage;
import com.vehicle.servicecenter.repository.*;
import com.vehicle.servicecenter.service.DashboardService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final Set<ServiceStage> COMPLETED_STAGES = Set.of(ServiceStage.DELIVERED);
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MMM yy");
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("EEE dd");

    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final MechanicRepository mechanicRepository;
    private final AppointmentRepository appointmentRepository;
    private final ServiceJobRepository serviceJobRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final SparePartRepository sparePartRepository;

    public DashboardServiceImpl(CustomerRepository customerRepository,
                                VehicleRepository vehicleRepository,
                                MechanicRepository mechanicRepository,
                                AppointmentRepository appointmentRepository,
                                ServiceJobRepository serviceJobRepository,
                                InvoiceRepository invoiceRepository,
                                PaymentRepository paymentRepository,
                                SparePartRepository sparePartRepository) {
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.mechanicRepository = mechanicRepository;
        this.appointmentRepository = appointmentRepository;
        this.serviceJobRepository = serviceJobRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.sparePartRepository = sparePartRepository;
    }

    @Override
    public DashboardStatsDto getAdminStats() {
        DashboardStatsDto dto = new DashboardStatsDto();
        LocalDate today = LocalDate.now();

        dto.setTotalCustomers(customerRepository.count());
        dto.setTotalVehicles(vehicleRepository.count());
        dto.setTotalMechanics(mechanicRepository.count());
        dto.setTodaysAppointments(appointmentRepository.countByAppointmentDate(today));
        dto.setPendingAppointments(appointmentRepository.countByStatus(AppointmentStatus.PENDING));
        dto.setVehiclesUnderService(serviceJobRepository.countByCurrentStageNotIn(COMPLETED_STAGES));
        dto.setReadyForDeliveryCount(serviceJobRepository.countByCurrentStage(ServiceStage.READY_FOR_DELIVERY));
        dto.setCompletedServices(serviceJobRepository.countByCurrentStageIn(COMPLETED_STAGES));
        BigDecimal totalRev = invoiceRepository.sumTotalRevenueCollected();
        BigDecimal pendingPay = invoiceRepository.sumPendingPayments();
        dto.setTotalRevenue(totalRev != null ? totalRev : BigDecimal.ZERO);
        dto.setPendingPayments(pendingPay != null ? pendingPay : BigDecimal.ZERO);
        dto.setLowStockParts(sparePartRepository.countLowStockParts());

        // Monthly revenue chart (last 6 months)
        List<String> monthlyLabels = new ArrayList<>();
        List<BigDecimal> monthlyRevenue = new ArrayList<>();
        YearMonth currentYm = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = currentYm.minusMonths(i);
            monthlyLabels.add(ym.format(MONTH_FMT));
            BigDecimal sum = paymentRepository.sumNetPaymentsBetween(
                    ym.atDay(1).atStartOfDay(),
                    ym.atEndOfMonth().atTime(LocalTime.MAX)
            );
            monthlyRevenue.add(sum != null ? sum : BigDecimal.ZERO);
        }
        dto.setMonthlyLabels(monthlyLabels);
        dto.setMonthlyRevenue(monthlyRevenue);

        // Weekly service statistics (last 7 days)
        List<String> weeklyLabels = new ArrayList<>();
        List<Long> weeklyCounts = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            weeklyLabels.add(day.format(DAY_FMT));
            weeklyCounts.add(serviceJobRepository.countByServiceStartDate(day));
        }
        dto.setWeeklyLabels(weeklyLabels);
        dto.setWeeklyServiceCounts(weeklyCounts);

        // Service categories & popular services
        List<Object[]> catData = serviceJobRepository.countGroupedByCategory();
        List<String> catLabels = new ArrayList<>();
        List<Long> catCounts = new ArrayList<>();
        for (Object[] row : catData) {
            catLabels.add((String) row[0]);
            catCounts.add(((Number) row[1]).longValue());
        }
        dto.setCategoryLabels(catLabels);
        dto.setCategoryCounts(catCounts);
        dto.setPopularServiceLabels(catLabels.size() > 5 ? catLabels.subList(0, 5) : catLabels);
        dto.setPopularServiceCounts(catCounts.size() > 5 ? catCounts.subList(0, 5) : catCounts);

        // Appointment status distribution
        List<String> apptLabels = new ArrayList<>();
        List<Long> apptCounts = new ArrayList<>();
        for (Object[] row : appointmentRepository.countGroupedByStatus()) {
            AppointmentStatus st = (AppointmentStatus) row[0];
            apptLabels.add(st.getDisplayName());
            apptCounts.add(((Number) row[1]).longValue());
        }
        dto.setAppointmentStatusLabels(apptLabels);
        dto.setAppointmentStatusCounts(apptCounts);

        return dto;
    }

    @Override
    public List<Customer> getRecentCustomers() {
        return customerRepository.findTop5ByOrderByCreatedAtDesc();
    }

    @Override
    public List<Appointment> getRecentAppointments() {
        return appointmentRepository.findTop5ByOrderByCreatedAtDesc();
    }

    @Override
    public List<ServiceJob> getReadyForDeliveryServices() {
        return serviceJobRepository.findByCurrentStageOrderByUpdatedAtDesc(ServiceStage.READY_FOR_DELIVERY);
    }

    @Override
    public List<ServiceJob> getLatestCompletedServices() {
        return serviceJobRepository.findTop5ByCurrentStageInOrderByUpdatedAtDesc(COMPLETED_STAGES);
    }

    @Override
    public List<Invoice> getRecentInvoices() {
        return invoiceRepository.findTop5ByOrderByCreatedAtDesc();
    }
}
