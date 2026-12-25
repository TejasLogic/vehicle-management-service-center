package com.vehicle.servicecenter.enums;

public enum PaymentStatus {
    UNPAID("Unpaid", "danger"),
    PARTIALLY_PAID("Partially Paid", "warning"),
    PAID("Paid", "success"),
    REFUNDED("Refunded", "secondary");

    private final String displayName;
    private final String badgeClass;

    PaymentStatus(String displayName, String badgeClass) {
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
