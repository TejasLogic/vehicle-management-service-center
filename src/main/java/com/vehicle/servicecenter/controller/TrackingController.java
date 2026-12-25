package com.vehicle.servicecenter.controller;

import com.vehicle.servicecenter.dto.TrackingResponseDto;
import com.vehicle.servicecenter.exception.ResourceNotFoundException;
import com.vehicle.servicecenter.repository.ServiceJobRepository;
import com.vehicle.servicecenter.security.SecurityService;
import com.vehicle.servicecenter.service.ServiceJobService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/tracking")
public class TrackingController {

    private final ServiceJobService serviceJobService;
    private final ServiceJobRepository serviceJobRepository;
    private final SecurityService securityService;

    public TrackingController(ServiceJobService serviceJobService,
                              ServiceJobRepository serviceJobRepository,
                              SecurityService securityService) {
        this.serviceJobService = serviceJobService;
        this.serviceJobRepository = serviceJobRepository;
        this.securityService = securityService;
    }

    @GetMapping
    public String trackPage(@RequestParam(required = false) String code, Model model) {
        if (securityService.isCustomer()) {
            model.addAttribute("myJobs", serviceJobRepository.findByCustomer_IdOrderByCreatedAtDesc(
                    securityService.getCurrentCustomer().getId()));
        } else if (securityService.isMechanic()) {
            model.addAttribute("myJobs", serviceJobRepository.findByAssignedMechanic_IdOrderByCreatedAtDesc(
                    securityService.getCurrentMechanic().getId()));
        } else {
            model.addAttribute("myJobs", serviceJobRepository.findAll().stream().limit(20).toList());
        }

        if (code != null && !code.isBlank()) {
            try {
                TrackingResponseDto tracking = serviceJobService.buildTrackingResponse(code.trim());
                model.addAttribute("tracking", tracking);
                model.addAttribute("searchCode", code.trim().toUpperCase());
            } catch (ResourceNotFoundException ex) {
                model.addAttribute("errorMessage", ex.getMessage());
            } catch (AccessDeniedException ex) {
                model.addAttribute("errorMessage", "You are not authorized to track service ID " + code.trim() + ".");
            }
        }
        return "tracking/index";
    }
}
