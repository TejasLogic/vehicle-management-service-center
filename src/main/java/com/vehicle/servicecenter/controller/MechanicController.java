package com.vehicle.servicecenter.controller;

import com.vehicle.servicecenter.dto.MechanicFormDto;
import com.vehicle.servicecenter.entity.Mechanic;
import com.vehicle.servicecenter.enums.AccountStatus;
import com.vehicle.servicecenter.enums.AvailabilityStatus;
import com.vehicle.servicecenter.exception.BusinessException;
import com.vehicle.servicecenter.repository.ServiceJobRepository;
import com.vehicle.servicecenter.service.MechanicService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/mechanics")
public class MechanicController {

    private final MechanicService mechanicService;
    private final ServiceJobRepository serviceJobRepository;

    public MechanicController(MechanicService mechanicService, ServiceJobRepository serviceJobRepository) {
        this.mechanicService = mechanicService;
        this.serviceJobRepository = serviceJobRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("workloads", mechanicService.getMechanicWorkloads());
        model.addAttribute("availabilities", AvailabilityStatus.values());
        return "mechanics/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new MechanicFormDto());
        model.addAttribute("statuses", AccountStatus.values());
        model.addAttribute("availabilities", AvailabilityStatus.values());
        model.addAttribute("editMode", false);
        return "mechanics/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") MechanicFormDto form,
                         BindingResult result,
                         RedirectAttributes ra,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("statuses", AccountStatus.values());
            model.addAttribute("availabilities", AvailabilityStatus.values());
            model.addAttribute("editMode", false);
            return "mechanics/form";
        }
        try {
            Mechanic m = mechanicService.createMechanic(form);
            ra.addFlashAttribute("successMessage", "Mechanic " + m.getUser().getFullName() + " added successfully.");
            return "redirect:/mechanics";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("statuses", AccountStatus.values());
            model.addAttribute("availabilities", AvailabilityStatus.values());
            model.addAttribute("editMode", false);
            return "mechanics/form";
        }
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Mechanic m = mechanicService.findById(id);
        model.addAttribute("mechanic", m);
        model.addAttribute("jobs", serviceJobRepository.findByAssignedMechanic_IdOrderByCreatedAtDesc(id));
        return "mechanics/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Mechanic m = mechanicService.findById(id);
        MechanicFormDto form = new MechanicFormDto();
        form.setId(m.getId());
        form.setFullName(m.getUser().getFullName());
        form.setEmail(m.getUser().getEmail());
        form.setPhone(m.getUser().getPhone());
        form.setAddress(m.getAddress());
        form.setSpecialization(m.getSpecialization());
        form.setExperienceYears(m.getExperienceYears());
        form.setAvailabilityStatus(m.getAvailabilityStatus());
        form.setSalary(m.getSalary());
        form.setJoiningDate(m.getJoiningDate());
        form.setStatus(m.getUser().getStatus());
        model.addAttribute("form", form);
        model.addAttribute("statuses", AccountStatus.values());
        model.addAttribute("availabilities", AvailabilityStatus.values());
        model.addAttribute("editMode", true);
        return "mechanics/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") MechanicFormDto form,
                         BindingResult result,
                         RedirectAttributes ra,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("statuses", AccountStatus.values());
            model.addAttribute("availabilities", AvailabilityStatus.values());
            model.addAttribute("editMode", true);
            return "mechanics/form";
        }
        try {
            mechanicService.updateMechanic(id, form);
            ra.addFlashAttribute("successMessage", "Mechanic updated successfully.");
            return "redirect:/mechanics/" + id;
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("statuses", AccountStatus.values());
            model.addAttribute("availabilities", AvailabilityStatus.values());
            model.addAttribute("editMode", true);
            return "mechanics/form";
        }
    }

    @PostMapping("/{id}/status")
    public String toggleStatus(@PathVariable Long id, @RequestParam AccountStatus status, RedirectAttributes ra) {
        mechanicService.updateStatus(id, status);
        ra.addFlashAttribute("successMessage", "Mechanic status updated to " + status.getDisplayName() + ".");
        return "redirect:/mechanics";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            mechanicService.deleteMechanic(id);
            ra.addFlashAttribute("successMessage", "Mechanic removed successfully.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/mechanics";
    }
}
