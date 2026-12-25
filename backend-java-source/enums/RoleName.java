package com.vehicle.servicecenter.enums;

public enum RoleName {
    ROLE_ADMIN("Admin"),
    ROLE_MECHANIC("Mechanic"),
    ROLE_CUSTOMER("Customer");

    private final String displayName;

    RoleName(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
