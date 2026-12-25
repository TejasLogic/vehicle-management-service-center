package com.vehicle.servicecenter.enums;

public enum PaymentMethod {
    CASH("Cash"),
    UPI("UPI"),
    CARD("Credit / Debit Card"),
    NET_BANKING("Net Banking"),
    CHEQUE("Cheque");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
