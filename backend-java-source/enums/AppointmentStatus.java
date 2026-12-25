package com.vehicle.servicecenter.enums;

public enum AppointmentStatus {
    PENDING("Pending", "warning"),
    APPROVED("Approved", "info"),
    REJECTED("Rejected", "danger"),
    RESCHEDULED("Rescheduled", "primary"),
    CANCELLED("Cancelled", "secondary"),
    COMPLETED("Completed", "success");

    private final String displayName;
    private final String badgeClass;

    AppointmentStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
