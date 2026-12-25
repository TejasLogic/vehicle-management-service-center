package com.vehicle.servicecenter.controller;

import com.vehicle.servicecenter.dto.DashboardStatsDto;
import com.vehicle.servicecenter.dto.TrackingResponseDto;
import com.vehicle.servicecenter.security.SecurityService;
import com.vehicle.servicecenter.service.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final DashboardService dashboardService;
    private final ServiceJobService serviceJobService;
    private final NotificationService notificationService;
    private final VehicleService vehicleService;
    private final InventoryService inventoryService;
    private final BillingService billingService;
    private final SecurityService securityService;

    public ApiController(DashboardService dashboardService,
                         ServiceJobService serviceJobService,
                         NotificationService notificationService,
                         VehicleService vehicleService,
                         InventoryService inventoryService,
                         BillingService billingService,
                         SecurityService securityService) {
        this.dashboardService = dashboardService;
        this.serviceJobService = serviceJobService;
        this.notificationService = notificationService;
        this.vehicleService = vehicleService;
        this.inventoryService = inventoryService;
        this.billingService = billingService;
        this.securityService = securityService;
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<DashboardStatsDto> getDashboardStats() {
        if (!securityService.isAdmin()) throw new AccessDeniedException("Admin only");
        return ResponseEntity.ok(dashboardService.getAdminStats());
    }

    @GetMapping("/tracking/{serviceCode}")
    public ResponseEntity<TrackingResponseDto> trackService(@PathVariable String serviceCode) {
        return ResponseEntity.ok(serviceJobService.buildTrackingResponse(serviceCode));
    }

    @GetMapping("/notifications/unread-count")
    public ResponseEntity<Map<String, Object>> unreadNotifications() {
        long count = notificationService.getUnreadCount(securityService.getCurrentUser().getId());
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }

    @GetMapping("/vehicles")
    public ResponseEntity<List<Map<String, Object>>> listVehicles() {
        var vehicles = securityService.isCustomer()
                ? vehicleService.findByCustomerId(securityService.getCurrentCustomer().getId())
                : vehicleService.findAll();
        List<Map<String, Object>> result = vehicles.stream().map(v -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", v.getId());
            m.put("registrationNumber", v.getRegistrationNumber());
            m.put("brand", v.getBrand());
            m.put("model", v.getModel());
            m.put("year", v.getManufacturingYear());
            m.put("fuelType", v.getFuelType().name());
            m.put("mileage", v.getCurrentMileage());
            m.put("ownerName", v.getCustomer().getUser().getFullName());
            return m;
        }).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/inventory/parts")
    public ResponseEntity<List<Map<String, Object>>> listParts() {
        if (securityService.isCustomer()) throw new AccessDeniedException("Not authorized");
        List<Map<String, Object>> result = inventoryService.findAllParts().stream().map(p -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", p.getId());
            m.put("partCode", p.getPartCode());
            m.put("name", p.getName());
            m.put("category", p.getCategory());
            m.put("sellingPrice", p.getSellingPrice());
            m.put("availableQuantity", p.getAvailableQuantity());
            m.put("lowStock", p.isLowStock());
            return m;
        }).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/invoices")
    public ResponseEntity<List<Map<String, Object>>> listInvoices() {
        if (securityService.isMechanic()) throw new AccessDeniedException("Not authorized");
        Long customerId = securityService.isCustomer() ? securityService.getCurrentCustomer().getId() : null;
        var page = billingService.searchInvoices(null, null, customerId, PageRequest.of(0, 50));
        List<Map<String, Object>> result = page.getContent().stream().map(i -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", i.getId());
            m.put("invoiceNumber", i.getInvoiceNumber());
            m.put("customerName", i.getCustomer().getUser().getFullName());
            m.put("vehicleReg", i.getVehicle().getRegistrationNumber());
            m.put("grandTotal", i.getGrandTotal());
            m.put("paidAmount", i.getPaidAmount());
            m.put("balanceDue", i.getBalanceDue());
            m.put("gstRate", i.getGstRate());
            m.put("paymentStatus", i.getPaymentStatus().name());
            return m;
        }).toList();
        return ResponseEntity.ok(result);
    }
}
