package com.vehicle.servicecenter.enums;

public enum AvailabilityStatus {
    AVAILABLE("Available", "success"),
    BUSY("Busy", "warning"),
    ON_LEAVE("On Leave", "secondary");

    private final String displayName;
    private final String badgeClass;

    AvailabilityStatus(String displayName, String badgeClass) {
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
