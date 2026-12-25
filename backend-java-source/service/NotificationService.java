package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.entity.Notification;
import com.vehicle.servicecenter.entity.User;
import com.vehicle.servicecenter.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface NotificationService {
    Notification notify(User user, NotificationType type, String title, String message, String referenceUrl, boolean sendEmailIfConfigured);
    void notifyAdmins(NotificationType type, String title, String message, String referenceUrl);
    Page<Notification> getUserNotifications(Long userId, Pageable pageable);
    List<Notification> getRecentNotifications(Long userId);
    long getUnreadCount(Long userId);
    void markAsRead(Long notificationId, Long userId);
    void markAllAsRead(Long userId);
    boolean isEmailConfigured();
}
