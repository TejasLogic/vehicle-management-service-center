package com.vehicle.servicecenter.enums;

public enum NotificationType {
    SERVICE_REMINDER("Service Reminder", "fa-calendar-check", "info"),
    APPOINTMENT_CONFIRMED("Appointment Confirmed", "fa-check-circle", "success"),
    APPOINTMENT_RESCHEDULED("Appointment Rescheduled", "fa-clock", "warning"),
    APPOINTMENT_REJECTED("Appointment Rejected", "fa-times-circle", "danger"),
    SERVICE_UPDATE("Service Update", "fa-wrench", "primary"),
    READY_FOR_DELIVERY("Ready for Delivery", "fa-car", "success"),
    INVOICE_GENERATED("Invoice Generated", "fa-file-invoice-dollar", "info"),
    PAYMENT_RECEIVED("Payment Received", "fa-indian-rupee-sign", "success"),
    LOW_STOCK_ALERT("Low Stock Alert", "fa-triangle-exclamation", "danger"),
    GENERAL("General", "fa-bell", "secondary");

    private final String displayName;
    private final String icon;
    private final String badgeClass;

    NotificationType(String displayName, String icon, String badgeClass) {
        this.displayName = displayName;
        this.icon = icon;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
