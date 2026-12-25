package com.vehicle.servicecenter.controller;

import com.vehicle.servicecenter.entity.ServiceContractor;
import com.vehicle.servicecenter.enums.AvailabilityStatus;
import com.vehicle.servicecenter.repository.ServiceContractorRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/contractors")
public class ContractorController {

    private final ServiceContractorRepository contractorRepository;

    public ContractorController(ServiceContractorRepository contractorRepository) {
        this.contractorRepository = contractorRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String search,
                       @RequestParam(required = false) String specialty,
                       @RequestParam(required = false) String city,
                       Model model) {
        List<ServiceContractor> contractors = contractorRepository.searchContractors(search, specialty, city);
        model.addAttribute("contractors", contractors);
        model.addAttribute("specialties", contractorRepository.findDistinctSpecialties());
        model.addAttribute("cities", contractorRepository.findDistinctCities());
        model.addAttribute("availabilities", AvailabilityStatus.values());
        model.addAttribute("search", search);
        model.addAttribute("selectedSpecialty", specialty);
        model.addAttribute("selectedCity", city);
        model.addAttribute("totalPartners", contractorRepository.count());
        model.addAttribute("availableCount", contractors.stream().filter(c -> c.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE).count());
        model.addAttribute("form", new ServiceContractor());
        return "contractors/index";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute ServiceContractor form, RedirectAttributes ra) {
        if (form.getRating() == null) form.setRating(new BigDecimal("4.8"));
        if (form.getCompletedJobs() == null) form.setCompletedJobs(0);
        if (form.getAvailabilityStatus() == null) form.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
        form.setVerified(true);
        contractorRepository.save(form);
        ra.addFlashAttribute("successMessage", "Specialist contractor '" + form.getCompanyName() + "' saved successfully.");
        return "redirect:/contractors";
    }

    @PostMapping("/{id}/toggle")
    public String toggleAvailability(@PathVariable Long id, RedirectAttributes ra) {
        contractorRepository.findById(id).ifPresent(c -> {
            c.setAvailabilityStatus(c.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE
                    ? AvailabilityStatus.BUSY : AvailabilityStatus.AVAILABLE);
            contractorRepository.save(c);
        });
        ra.addFlashAttribute("successMessage", "Contractor availability updated.");
        return "redirect:/contractors";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        contractorRepository.deleteById(id);
        ra.addFlashAttribute("successMessage", "Contractor removed.");
        return "redirect:/contractors";
    }
}
