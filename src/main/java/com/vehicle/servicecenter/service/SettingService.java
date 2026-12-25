package com.vehicle.servicecenter.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface SettingService {
    String getValue(String key, String defaultValue);
    void setValue(String key, String value, String description);
    BigDecimal getDefaultGstRate();
    int getMaxAppointmentsPerSlot();
    List<LocalDate> getUnavailableDates();
    boolean isDateUnavailable(LocalDate date);
    Map<String, String> getCompanyInfo();
    Map<String, String> getAllSettings();
    void updateSettings(Map<String, String> settings);
}
