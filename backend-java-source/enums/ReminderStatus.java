package com.vehicle.servicecenter.enums;

public enum ReminderStatus {
    UPCOMING("Upcoming", "info"),
    DUE("Due Now", "warning"),
    OVERDUE("Overdue", "danger"),
    SENT("Notified", "primary"),
    COMPLETED("Completed", "success"),
    DISMISSED("Dismissed", "secondary");

    private final String displayName;
    private final String badgeClass;

    ReminderStatus(String displayName, String badgeClass) {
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
