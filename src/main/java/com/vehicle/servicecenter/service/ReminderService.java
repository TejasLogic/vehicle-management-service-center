package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.entity.ServiceJob;
import com.vehicle.servicecenter.entity.ServiceReminder;

import java.util.List;

public interface ReminderService {
    void createOrUpdateReminderAfterService(ServiceJob completedJob);
    List<ServiceReminder> getCustomerReminders(Long customerId);
    List<ServiceReminder> getAllReminders();
    void dismissReminder(Long reminderId, Long enforcedCustomerId);
    void processDueReminders();
}
