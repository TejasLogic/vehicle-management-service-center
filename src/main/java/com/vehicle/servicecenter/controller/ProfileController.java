package com.vehicle.servicecenter.controller;

import com.vehicle.servicecenter.dto.PasswordChangeDto;
import com.vehicle.servicecenter.dto.ProfileUpdateDto;
import com.vehicle.servicecenter.entity.User;
import com.vehicle.servicecenter.exception.BusinessException;
import com.vehicle.servicecenter.security.SecurityService;
import com.vehicle.servicecenter.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final SecurityService securityService;
    private final AuthService authService;

    public ProfileController(SecurityService securityService, AuthService authService) {
        this.securityService = securityService;
        this.authService = authService;
    }

    @GetMapping
    public String viewProfile(Model model) {
        User user = securityService.getCurrentUser();
        ProfileUpdateDto profileForm = new ProfileUpdateDto();
        profileForm.setFullName(user.getFullName());
        profileForm.setPhone(user.getPhone());

        if (securityService.isCustomer()) {
            var c = securityService.getCurrentCustomer();
            profileForm.setAddress(c.getAddress());
            profileForm.setCity(c.getCity());
            profileForm.setState(c.getState());
            profileForm.setPincode(c.getPincode());
            model.addAttribute("customer", c);
        } else if (securityService.isMechanic()) {
            var m = securityService.getCurrentMechanic();
            profileForm.setAddress(m.getAddress());
            model.addAttribute("mechanic", m);
        }

        model.addAttribute("user", user);
        model.addAttribute("profileForm", profileForm);
        model.addAttribute("passwordForm", new PasswordChangeDto());
        return "profile/index";
    }

    @PostMapping("/update")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileUpdateDto profileForm,
                                BindingResult result,
                                RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("errorMessage", "Please provide valid profile details.");
            return "redirect:/profile";
        }
        authService.updateProfile(securityService.getCurrentUser(), profileForm);
        ra.addFlashAttribute("successMessage", "Profile updated successfully.");
        return "redirect:/profile";
    }

    @PostMapping("/password")
    public String changePassword(@Valid @ModelAttribute("passwordForm") PasswordChangeDto passwordForm,
                                 BindingResult result,
                                 RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("errorMessage", "Please check password fields (minimum 6 characters).");
            return "redirect:/profile";
        }
        try {
            authService.changePassword(securityService.getCurrentUser(), passwordForm);
            ra.addFlashAttribute("successMessage", "Password changed successfully.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/profile";
    }
}
