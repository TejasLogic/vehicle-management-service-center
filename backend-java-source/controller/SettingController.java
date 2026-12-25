package com.vehicle.servicecenter.controller;

import com.vehicle.servicecenter.entity.ServiceCategory;
import com.vehicle.servicecenter.repository.ServiceCategoryRepository;
import com.vehicle.servicecenter.service.NotificationService;
import com.vehicle.servicecenter.service.SettingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Map;

@Controller
@RequestMapping("/settings")
public class SettingController {

    private final SettingService settingService;
    private final ServiceCategoryRepository categoryRepository;
    private final NotificationService notificationService;

    public SettingController(SettingService settingService,
                             ServiceCategoryRepository categoryRepository,
                             NotificationService notificationService) {
        this.settingService = settingService;
        this.categoryRepository = categoryRepository;
        this.notificationService = notificationService;
    }

    @GetMapping
    public String settingsPage(Model model) {
        model.addAttribute("settings", settingService.getAllSettings());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("emailConfigured", notificationService.isEmailConfigured());
        return "settings/index";
    }

    @PostMapping
    public String saveSettings(@RequestParam Map<String, String> params, RedirectAttributes ra) {
        params.remove("_csrf");
        settingService.updateSettings(params);
        ra.addFlashAttribute("successMessage", "System settings saved successfully.");
        return "redirect:/settings";
    }

    @PostMapping("/categories")
    public String addCategory(@RequestParam String name,
                              @RequestParam(required = false) String description,
                              @RequestParam BigDecimal basePrice,
                              @RequestParam BigDecimal estimatedHours,
                              RedirectAttributes ra) {
        ServiceCategory cat = new ServiceCategory(name.trim(), description, basePrice, estimatedHours);
        categoryRepository.save(cat);
        ra.addFlashAttribute("successMessage", "Service category '" + name + "' added.");
        return "redirect:/settings";
    }

    @PostMapping("/categories/{id}/toggle")
    public String toggleCategory(@PathVariable Long id, RedirectAttributes ra) {
        categoryRepository.findById(id).ifPresent(cat -> {
            cat.setActive(!cat.isActive());
            categoryRepository.save(cat);
        });
        ra.addFlashAttribute("successMessage", "Service category status updated.");
        return "redirect:/settings";
    }
}
