package com.vehicle.servicecenter.enums;

public enum TransactionType {
    PURCHASE("Stock Purchase", "success"),
    SERVICE_ISSUE("Issued to Service", "warning"),
    SERVICE_RETURN("Returned from Service", "info"),
    ADJUSTMENT("Manual Adjustment", "secondary");

    private final String displayName;
    private final String badgeClass;

    TransactionType(String displayName, String badgeClass) {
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
