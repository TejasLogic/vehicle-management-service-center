package com.vehicle.servicecenter.controller;

import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.entity.Invoice;
import com.vehicle.servicecenter.entity.Mechanic;
import com.vehicle.servicecenter.entity.ServiceJob;
import com.vehicle.servicecenter.enums.AppointmentStatus;
import com.vehicle.servicecenter.enums.ServiceStage;
import com.vehicle.servicecenter.repository.AppointmentRepository;
import com.vehicle.servicecenter.repository.InvoiceRepository;
import com.vehicle.servicecenter.repository.ServiceJobRepository;
import com.vehicle.servicecenter.repository.VehicleRepository;
import com.vehicle.servicecenter.security.SecurityService;
import com.vehicle.servicecenter.service.DashboardService;
import com.vehicle.servicecenter.service.InventoryService;
import com.vehicle.servicecenter.service.ReminderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
public class DashboardController {

    private static final Set<ServiceStage> DELIVERED_ONLY = Set.of(ServiceStage.DELIVERED);
    private static final Set<ServiceStage> MECHANIC_DONE = Set.of(ServiceStage.READY_FOR_DELIVERY, ServiceStage.DELIVERED);

    private final DashboardService dashboardService;
    private final InventoryService inventoryService;
    private final ReminderService reminderService;
    private final SecurityService securityService;
    private final ServiceJobRepository serviceJobRepository;
    private final VehicleRepository vehicleRepository;
    private final AppointmentRepository appointmentRepository;
    private final InvoiceRepository invoiceRepository;

    public DashboardController(DashboardService dashboardService,
                               InventoryService inventoryService,
                               ReminderService reminderService,
                               SecurityService securityService,
                               ServiceJobRepository serviceJobRepository,
                               VehicleRepository vehicleRepository,
                               AppointmentRepository appointmentRepository,
                               InvoiceRepository invoiceRepository) {
        this.dashboardService = dashboardService;
        this.inventoryService = inventoryService;
        this.reminderService = reminderService;
        this.securityService = securityService;
        this.serviceJobRepository = serviceJobRepository;
        this.vehicleRepository = vehicleRepository;
        this.appointmentRepository = appointmentRepository;
        this.invoiceRepository = invoiceRepository;
    }

    private Map<Long, Invoice> buildInvoiceMap(Collection<ServiceJob> jobs) {
        Map<Long, Invoice> map = new HashMap<>();
        for (ServiceJob j : jobs) {
            invoiceRepository.findByServiceJob_Id(j.getId()).ifPresent(inv -> map.put(j.getId(), inv));
        }
        return map;
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        List<ServiceJob> readyForDeliveryJobs = dashboardService.getReadyForDeliveryServices();
        List<ServiceJob> completedServices = dashboardService.getLatestCompletedServices();
        Map<Long, Invoice> jobInvoiceMap = buildInvoiceMap(readyForDeliveryJobs);
        jobInvoiceMap.putAll(buildInvoiceMap(completedServices));

        model.addAttribute("stats", dashboardService.getAdminStats());
        model.addAttribute("recentCustomers", dashboardService.getRecentCustomers());
        model.addAttribute("recentAppointments", dashboardService.getRecentAppointments());
        model.addAttribute("readyForDeliveryJobs", readyForDeliveryJobs);
        model.addAttribute("completedServices", completedServices);
        model.addAttribute("jobInvoiceMap", jobInvoiceMap);
        model.addAttribute("recentInvoices", dashboardService.getRecentInvoices());
        model.addAttribute("lowStockList", inventoryService.findLowStockParts());
        return "dashboard/admin";
    }

    @GetMapping("/mechanic/dashboard")
    public String mechanicDashboard(Model model) {
        Mechanic mechanic = securityService.getCurrentMechanic();
        List<ServiceJob> jobs = serviceJobRepository.findByAssignedMechanic_IdOrderByCreatedAtDesc(mechanic.getId());
        long totalAssigned = jobs.size();
        long pendingJobs = jobs.stream().filter(j -> j.getCurrentStage() == ServiceStage.VEHICLE_RECEIVED || j.getCurrentStage() == ServiceStage.INITIAL_INSPECTION).count();
        long inProgress = jobs.stream().filter(j -> !MECHANIC_DONE.contains(j.getCurrentStage()) && j.getCurrentStage() != ServiceStage.VEHICLE_RECEIVED && j.getCurrentStage() != ServiceStage.INITIAL_INSPECTION).count();
        long completed = jobs.stream().filter(j -> MECHANIC_DONE.contains(j.getCurrentStage())).count();
        long awaitingApproval = jobs.stream().filter(j -> j.getCurrentStage() == ServiceStage.READY_FOR_DELIVERY).count();

        model.addAttribute("mechanic", mechanic);
        model.addAttribute("totalAssigned", totalAssigned);
        model.addAttribute("pendingJobs", pendingJobs);
        model.addAttribute("inProgressJobs", inProgress);
        model.addAttribute("completedJobs", completed);
        model.addAttribute("awaitingApprovalJobs", awaitingApproval);
        model.addAttribute("jobs", jobs);
        model.addAttribute("jobInvoiceMap", buildInvoiceMap(jobs));
        model.addAttribute("stages", ServiceStage.mechanicStages());
        return "dashboard/mechanic";
    }

    @GetMapping("/customer/dashboard")
    public String customerDashboard(Model model) {
        Customer customer = securityService.getCurrentCustomer();
        var vehicles = vehicleRepository.findByCustomer_IdOrderByCreatedAtDesc(customer.getId());
        var appointments = appointmentRepository.findByCustomer_IdOrderByAppointmentDateDescCreatedAtDesc(customer.getId());
        var jobs = serviceJobRepository.findByCustomer_IdOrderByCreatedAtDesc(customer.getId());
        var invoices = invoiceRepository.findByCustomer_IdOrderByInvoiceDateDescCreatedAtDesc(customer.getId());
        var reminders = reminderService.getCustomerReminders(customer.getId());
        var activeJobs = jobs.stream().filter(j -> !DELIVERED_ONLY.contains(j.getCurrentStage())).limit(5).toList();

        model.addAttribute("customer", customer);
        model.addAttribute("vehicleCount", vehicles.size());
        model.addAttribute("pendingAppointments", appointments.stream().filter(a -> a.getStatus() == AppointmentStatus.PENDING || a.getStatus() == AppointmentStatus.APPROVED).count());
        model.addAttribute("activeServices", jobs.stream().filter(j -> !DELIVERED_ONLY.contains(j.getCurrentStage())).count());
        model.addAttribute("vehicles", vehicles);
        model.addAttribute("recentAppointments", appointments.stream().limit(5).toList());
        model.addAttribute("activeJobs", activeJobs);
        model.addAttribute("jobInvoiceMap", buildInvoiceMap(activeJobs));
        model.addAttribute("recentInvoices", invoices.stream().limit(5).toList());
        model.addAttribute("reminders", reminders);
        return "dashboard/customer";
    }
}
