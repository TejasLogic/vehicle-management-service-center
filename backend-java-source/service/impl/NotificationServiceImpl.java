package com.vehicle.servicecenter.service.impl;

import com.vehicle.servicecenter.entity.Notification;
import com.vehicle.servicecenter.entity.User;
import com.vehicle.servicecenter.enums.NotificationType;
import com.vehicle.servicecenter.enums.RoleName;
import com.vehicle.servicecenter.exception.ResourceNotFoundException;
import com.vehicle.servicecenter.repository.NotificationRepository;
import com.vehicle.servicecenter.repository.UserRepository;
import com.vehicle.servicecenter.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${app.mail.from:no-reply@autocarepro.in}")
    private String mailFrom;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   UserRepository userRepository,
                                   @Autowired(required = false) JavaMailSender mailSender) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.mailSender = mailSender;
    }

    @Override
    public boolean isEmailConfigured() {
        return mailEnabled && mailSender != null && mailHost != null && !mailHost.isBlank();
    }

    @Override
    @Transactional
    public Notification notify(User user, NotificationType type, String title, String message, String referenceUrl, boolean sendEmailIfConfigured) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type != null ? type : NotificationType.GENERAL);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setReferenceUrl(referenceUrl);
        notification.setRead(false);
        notification.setEmailSent(false);

        if (sendEmailIfConfigured && isEmailConfigured() && user.getEmail() != null) {
            try {
                SimpleMailMessage mail = new SimpleMailMessage();
                mail.setFrom(mailFrom);
                mail.setTo(user.getEmail());
                mail.setSubject("[AutoCare Pro] " + title);
                mail.setText(message);
                mailSender.send(mail);
                notification.setEmailSent(true);
            } catch (Exception ex) {
                log.warn("Email delivery failed for {} (falling back to in-app notification): {}", user.getEmail(), ex.getMessage());
                notification.setEmailSent(false);
            }
        }
        return notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void notifyAdmins(NotificationType type, String title, String message, String referenceUrl) {
        List<User> admins = userRepository.findByRole_Name(RoleName.ROLE_ADMIN);
        for (User admin : admins) {
            notify(admin, type, title, message, referenceUrl, false);
        }
    }

    @Override
    public Page<Notification> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUser_IdOrderByCreatedAtDesc(userId, pageable);
    }

    @Override
    public List<Notification> getRecentNotifications(Long userId) {
        return notificationRepository.findTop10ByUser_IdOrderByCreatedAtDesc(userId);
    }

    @Override
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUser_IdAndReadFalse(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!n.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Cannot modify another user's notification");
        }
        n.setRead(true);
        notificationRepository.save(n);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> unread = notificationRepository.findByUser_IdAndReadFalse(userId);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }
}
