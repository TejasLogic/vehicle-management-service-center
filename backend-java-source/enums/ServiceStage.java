package com.vehicle.servicecenter.enums;

public enum ServiceStage {
    VEHICLE_RECEIVED("Vehicle Received", "fa-car-side", 1, "info"),
    INITIAL_INSPECTION("Initial Inspection", "fa-clipboard-check", 2, "primary"),
    PROBLEM_DIAGNOSED("Problem Diagnosed", "fa-magnifying-glass", 3, "warning"),
    REPAIR_IN_PROGRESS("Repair In Progress", "fa-screwdriver-wrench", 4, "warning"),
    SPARE_PARTS_REPLACEMENT("Spare Parts Replacement", "fa-gears", 5, "primary"),
    QUALITY_CHECK("Quality Check", "fa-shield-halved", 6, "info"),
    READY_FOR_DELIVERY("Ready For Delivery", "fa-circle-check", 7, "success"),
    DELIVERED("Delivered", "fa-flag-checkered", 8, "success");

    private final String displayName;
    private final String icon;
    private final int order;
    private final String badgeClass;

    ServiceStage(String displayName, String icon, int order, String badgeClass) {
        this.displayName = displayName;
        this.icon = icon;
        this.order = order;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }

    public int getOrder() {
        return order;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean isCompleted() {
        return this == READY_FOR_DELIVERY || this == DELIVERED;
    }

    public int getProgressPercent() {
        return (int) Math.round((this.order / 8.0) * 100);
    }
}
