package com.vehicle.servicecenter.enums;

public enum VehicleType {
    HATCHBACK("Hatchback"),
    SEDAN("Sedan"),
    SUV("SUV"),
    MUV("MUV"),
    TWO_WHEELER("Two Wheeler"),
    COMMERCIAL("Commercial"),
    PICKUP("Pickup Truck");

    private final String displayName;

    VehicleType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
