package com.vehicle.servicecenter.service.impl;

import com.vehicle.servicecenter.entity.ServiceJob;
import com.vehicle.servicecenter.entity.ServiceReminder;
import com.vehicle.servicecenter.entity.Vehicle;
import com.vehicle.servicecenter.enums.NotificationType;
import com.vehicle.servicecenter.enums.ReminderStatus;
import com.vehicle.servicecenter.exception.ResourceNotFoundException;
import com.vehicle.servicecenter.repository.ServiceReminderRepository;
import com.vehicle.servicecenter.service.NotificationService;
import com.vehicle.servicecenter.service.ReminderService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class ReminderServiceImpl implements ReminderService {

    private static final Set<ReminderStatus> ACTIVE_STATUSES = Set.of(ReminderStatus.UPCOMING, ReminderStatus.DUE, ReminderStatus.OVERDUE, ReminderStatus.SENT);

    private final ServiceReminderRepository reminderRepository;
    private final NotificationService notificationService;

    public ReminderServiceImpl(ServiceReminderRepository reminderRepository,
                               NotificationService notificationService) {
        this.reminderRepository = reminderRepository;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public void createOrUpdateReminderAfterService(ServiceJob completedJob) {
        Vehicle v = completedJob.getVehicle();
        int intervalMonths = v.getServiceIntervalMonths() != null ? v.getServiceIntervalMonths() : 6;
        int intervalKm = v.getServiceIntervalKm() != null ? v.getServiceIntervalKm() : 10000;
        LocalDate baseDate = completedJob.getActualCompletionDate() != null ? completedJob.getActualCompletionDate() : LocalDate.now();
        int baseMileage = completedJob.getOdometerReading() != null ? completedJob.getOdometerReading() : v.getCurrentMileage();

        // Mark previous active reminders for this vehicle as completed
        List<ServiceReminder> existing = reminderRepository.findByVehicle_IdAndStatusIn(v.getId(), ACTIVE_STATUSES);
        existing.forEach(r -> r.setStatus(ReminderStatus.COMPLETED));
        reminderRepository.saveAll(existing);

        ServiceReminder reminder = new ServiceReminder();
        reminder.setCustomer(completedJob.getCustomer());
        reminder.setVehicle(v);
        reminder.setLastServiceDate(baseDate);
        reminder.setNextServiceDate(baseDate.plusMonths(intervalMonths));
        reminder.setRecommendedMileage(baseMileage + intervalKm);
        reminder.setIntervalMonths(intervalMonths);
        reminder.setIntervalKm(intervalKm);
        reminder.setTitle("Next Scheduled Maintenance for " + v.getRegistrationNumber());
        reminder.setMessage("Recommended service after " + intervalMonths + " months or at "
                + String.format("%,d", baseMileage + intervalKm) + " km, whichever comes first.");
        reminder.setStatus(ReminderStatus.UPCOMING);
        reminderRepository.save(reminder);
    }

    @Override
    public List<ServiceReminder> getCustomerReminders(Long customerId) {
        return reminderRepository.findByCustomer_IdOrderByNextServiceDateAsc(customerId);
    }

    @Override
    public List<ServiceReminder> getAllReminders() {
        return reminderRepository.findAllByOrderByNextServiceDateAsc();
    }

    @Override
    @Transactional
    public void dismissReminder(Long reminderId, Long enforcedCustomerId) {
        ServiceReminder r = reminderRepository.findById(reminderId)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found"));
        if (enforcedCustomerId != null && !r.getCustomer().getId().equals(enforcedCustomerId)) {
            throw new AccessDeniedException("Unauthorized");
        }
        r.setStatus(ReminderStatus.DISMISSED);
        reminderRepository.save(r);
    }

    @Override
    @Transactional
    @Scheduled(cron = "0 0 9 * * *")
    public void processDueReminders() {
        LocalDate threshold = LocalDate.now().plusDays(7);
        List<ServiceReminder> dueList = reminderRepository.findByNextServiceDateLessThanEqualAndStatusIn(
                threshold, Set.of(ReminderStatus.UPCOMING));
        for (ServiceReminder r : dueList) {
            boolean overdue = r.getNextServiceDate().isBefore(LocalDate.now());
            r.setStatus(overdue ? ReminderStatus.OVERDUE : ReminderStatus.DUE);
            reminderRepository.save(r);
            notificationService.notify(
                    r.getCustomer().getUser(),
                    NotificationType.SERVICE_REMINDER,
                    overdue ? "Service Overdue: " + r.getVehicle().getRegistrationNumber()
                            : "Upcoming Service Reminder",
                    r.getMessage() + " (Due: " + r.getNextServiceDate() + ")",
                    "/appointments/new",
                    true
            );
        }
    }
}
