package com.vehicle.servicecenter.service.impl;

import com.vehicle.servicecenter.entity.AppSetting;
import com.vehicle.servicecenter.repository.AppSettingRepository;
import com.vehicle.servicecenter.service.SettingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class SettingServiceImpl implements SettingService {

    private final AppSettingRepository settingRepository;

    @Value("${app.default-gst-rate:18.00}")
    private String defaultGstRate;
    @Value("${app.company.name:AutoCare Pro Service Center}")
    private String companyName;
    @Value("${app.company.address:42 Industrial Estate, Ring Road, Bengaluru - 560001}")
    private String companyAddress;
    @Value("${app.company.phone:+91 80 4567 8900}")
    private String companyPhone;
    @Value("${app.company.email:service@autocarepro.in}")
    private String companyEmail;
    @Value("${app.company.gstin:29AABCA1234F1Z5}")
    private String companyGstin;

    public SettingServiceImpl(AppSettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    @Override
    public String getValue(String key, String defaultValue) {
        return settingRepository.findBySettingKey(key)
                .map(AppSetting::getSettingValue)
                .filter(v -> v != null && !v.isBlank())
                .orElse(defaultValue);
    }

    @Override
    @Transactional
    public void setValue(String key, String value, String description) {
        AppSetting setting = settingRepository.findBySettingKey(key)
                .orElseGet(() -> new AppSetting(key, value, description));
        setting.setSettingValue(value != null ? value.trim() : "");
        if (description != null) {
            setting.setDescription(description);
        }
        settingRepository.save(setting);
    }

    @Override
    public BigDecimal getDefaultGstRate() {
        try {
            return new BigDecimal(getValue("billing.default_gst_rate", defaultGstRate));
        } catch (NumberFormatException e) {
            return new BigDecimal("18.00");
        }
    }

    @Override
    public int getMaxAppointmentsPerSlot() {
        try {
            return Math.max(1, Integer.parseInt(getValue("appointment.max_per_slot", "4")));
        } catch (NumberFormatException e) {
            return 4;
        }
    }

    @Override
    public List<LocalDate> getUnavailableDates() {
        String raw = getValue("appointment.unavailable_dates", "");
        if (raw.isBlank()) return List.of();
        List<LocalDate> dates = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    dates.add(LocalDate.parse(trimmed));
                } catch (DateTimeParseException ignored) {}
            }
        }
        return dates;
    }

    @Override
    public boolean isDateUnavailable(LocalDate date) {
        if (date == null) return true;
        return getUnavailableDates().contains(date);
    }

    @Override
    public Map<String, String> getCompanyInfo() {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("company.name", getValue("company.name", companyName));
        info.put("company.address", getValue("company.address", companyAddress));
        info.put("company.phone", getValue("company.phone", companyPhone));
        info.put("company.email", getValue("company.email", companyEmail));
        info.put("company.gstin", getValue("company.gstin", companyGstin));
        return info;
    }

    @Override
    public Map<String, String> getAllSettings() {
        Map<String, String> map = new LinkedHashMap<>(getCompanyInfo());
        map.put("billing.default_gst_rate", getValue("billing.default_gst_rate", defaultGstRate));
        map.put("appointment.max_per_slot", getValue("appointment.max_per_slot", "4"));
        map.put("appointment.unavailable_dates", getValue("appointment.unavailable_dates", ""));
        map.put("appointment.time_slots", getValue("appointment.time_slots",
                "09:00 AM - 11:00 AM,11:00 AM - 01:00 PM,02:00 PM - 04:00 PM,04:00 PM - 06:00 PM"));
        return map;
    }

    @Override
    @Transactional
    public void updateSettings(Map<String, String> settings) {
        Map<String, String> descriptions = Map.of(
                "company.name", "Service Center Display Name",
                "company.address", "Registered Business Address",
                "company.phone", "Contact Phone Number",
                "company.email", "Support Email Address",
                "company.gstin", "Indian GST Identification Number",
                "billing.default_gst_rate", "Default GST Tax Rate (%)",
                "appointment.max_per_slot", "Maximum Appointments Allowed Per Time Slot",
                "appointment.unavailable_dates", "Holiday / Closed Dates (comma-separated YYYY-MM-DD)",
                "appointment.time_slots", "Available Booking Time Slots (comma-separated)"
        );
        settings.forEach((k, v) -> {
            if (descriptions.containsKey(k)) {
                setValue(k, v, descriptions.get(k));
            }
        });
    }
}
