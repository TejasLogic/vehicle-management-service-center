package com.vehicle.servicecenter.config;

import com.vehicle.servicecenter.entity.ServiceCategory;
import com.vehicle.servicecenter.entity.User;
import com.vehicle.servicecenter.repository.AppSettingRepository;
import com.vehicle.servicecenter.repository.NotificationRepository;
import com.vehicle.servicecenter.repository.ServiceCategoryRepository;
import com.vehicle.servicecenter.security.SecurityService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.Optional;

@ControllerAdvice
public class GlobalModelAdvice {

    private final SecurityService securityService;
    private final NotificationRepository notificationRepository;
    private final AppSettingRepository settingRepository;
    private final ServiceCategoryRepository categoryRepository;

    @Value("${app.company.name:AutoCare Pro Service Center}")
    private String defaultCompanyName;

    public GlobalModelAdvice(SecurityService securityService,
                             NotificationRepository notificationRepository,
                             AppSettingRepository settingRepository,
                             ServiceCategoryRepository categoryRepository) {
        this.securityService = securityService;
        this.notificationRepository = notificationRepository;
        this.settingRepository = settingRepository;
        this.categoryRepository = categoryRepository;
    }

    @ModelAttribute("navCategories")
    public List<ServiceCategory> navCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc();
    }

    @ModelAttribute("currentUser")
    public User currentUser() {
        return securityService.getCurrentUserOptional().orElse(null);
    }

    @ModelAttribute("unreadNotifications")
    public long unreadNotifications() {
        Optional<User> user = securityService.getCurrentUserOptional();
        return user.map(u -> notificationRepository.countByUser_IdAndReadFalse(u.getId())).orElse(0L);
    }

    @ModelAttribute("currentUri")
    public String currentUri(HttpServletRequest request) {
        return request != null ? request.getRequestURI() : "";
    }

    @ModelAttribute("brandName")
    public String brandName() {
        return settingRepository.findBySettingKey("company.name")
                .map(s -> s.getSettingValue() != null && !s.getSettingValue().isBlank() ? s.getSettingValue() : defaultCompanyName)
                .orElse(defaultCompanyName);
    }
}
