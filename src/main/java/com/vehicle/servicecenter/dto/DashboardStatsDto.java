package com.vehicle.servicecenter.dto;

import java.math.BigDecimal;
import java.util.List;

public class DashboardStatsDto {
    private long totalCustomers;
    private long totalVehicles;
    private long totalMechanics;
    private long todaysAppointments;
    private long pendingAppointments;
    private long vehiclesUnderService;
    private long readyForDeliveryCount;
    private long completedServices;
    private BigDecimal totalRevenue = BigDecimal.ZERO;
    private BigDecimal pendingPayments = BigDecimal.ZERO;
    private long lowStockParts;

    private List<String> monthlyLabels;
    private List<BigDecimal> monthlyRevenue;

    private List<String> weeklyLabels;
    private List<Long> weeklyServiceCounts;

    private List<String> categoryLabels;
    private List<Long> categoryCounts;

    private List<String> appointmentStatusLabels;
    private List<Long> appointmentStatusCounts;

    private List<String> popularServiceLabels;
    private List<Long> popularServiceCounts;

    public long getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(long totalCustomers) { this.totalCustomers = totalCustomers; }
    public long getTotalVehicles() { return totalVehicles; }
    public void setTotalVehicles(long totalVehicles) { this.totalVehicles = totalVehicles; }
    public long getTotalMechanics() { return totalMechanics; }
    public void setTotalMechanics(long totalMechanics) { this.totalMechanics = totalMechanics; }
    public long getTodaysAppointments() { return todaysAppointments; }
    public void setTodaysAppointments(long todaysAppointments) { this.todaysAppointments = todaysAppointments; }
    public long getPendingAppointments() { return pendingAppointments; }
    public void setPendingAppointments(long pendingAppointments) { this.pendingAppointments = pendingAppointments; }
    public long getVehiclesUnderService() { return vehiclesUnderService; }
    public void setVehiclesUnderService(long vehiclesUnderService) { this.vehiclesUnderService = vehiclesUnderService; }
    public long getReadyForDeliveryCount() { return readyForDeliveryCount; }
    public void setReadyForDeliveryCount(long readyForDeliveryCount) { this.readyForDeliveryCount = readyForDeliveryCount; }
    public long getCompletedServices() { return completedServices; }
    public void setCompletedServices(long completedServices) { this.completedServices = completedServices; }
    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
    public BigDecimal getPendingPayments() { return pendingPayments; }
    public void setPendingPayments(BigDecimal pendingPayments) { this.pendingPayments = pendingPayments; }
    public long getLowStockParts() { return lowStockParts; }
    public void setLowStockParts(long lowStockParts) { this.lowStockParts = lowStockParts; }

    public List<String> getMonthlyLabels() { return monthlyLabels; }
    public void setMonthlyLabels(List<String> monthlyLabels) { this.monthlyLabels = monthlyLabels; }
    public List<BigDecimal> getMonthlyRevenue() { return monthlyRevenue; }
    public void setMonthlyRevenue(List<BigDecimal> monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }
    public List<String> getWeeklyLabels() { return weeklyLabels; }
    public void setWeeklyLabels(List<String> weeklyLabels) { this.weeklyLabels = weeklyLabels; }
    public List<Long> getWeeklyServiceCounts() { return weeklyServiceCounts; }
    public void setWeeklyServiceCounts(List<Long> weeklyServiceCounts) { this.weeklyServiceCounts = weeklyServiceCounts; }
    public List<String> getCategoryLabels() { return categoryLabels; }
    public void setCategoryLabels(List<String> categoryLabels) { this.categoryLabels = categoryLabels; }
    public List<Long> getCategoryCounts() { return categoryCounts; }
    public void setCategoryCounts(List<Long> categoryCounts) { this.categoryCounts = categoryCounts; }
    public List<String> getAppointmentStatusLabels() { return appointmentStatusLabels; }
    public void setAppointmentStatusLabels(List<String> appointmentStatusLabels) { this.appointmentStatusLabels = appointmentStatusLabels; }
    public List<Long> getAppointmentStatusCounts() { return appointmentStatusCounts; }
    public void setAppointmentStatusCounts(List<Long> appointmentStatusCounts) { this.appointmentStatusCounts = appointmentStatusCounts; }
    public List<String> getPopularServiceLabels() { return popularServiceLabels; }
    public void setPopularServiceLabels(List<String> popularServiceLabels) { this.popularServiceLabels = popularServiceLabels; }
    public List<Long> getPopularServiceCounts() { return popularServiceCounts; }
    public void setPopularServiceCounts(List<Long> popularServiceCounts) { this.popularServiceCounts = popularServiceCounts; }
}
