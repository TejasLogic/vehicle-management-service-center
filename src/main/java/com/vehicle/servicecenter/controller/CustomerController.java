package com.vehicle.servicecenter.controller;

import com.vehicle.servicecenter.dto.CustomerFormDto;
import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.enums.AccountStatus;
import com.vehicle.servicecenter.exception.BusinessException;
import com.vehicle.servicecenter.repository.AppointmentRepository;
import com.vehicle.servicecenter.repository.InvoiceRepository;
import com.vehicle.servicecenter.repository.ServiceJobRepository;
import com.vehicle.servicecenter.repository.VehicleRepository;
import com.vehicle.servicecenter.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final VehicleRepository vehicleRepository;
    private final AppointmentRepository appointmentRepository;
    private final ServiceJobRepository serviceJobRepository;
    private final InvoiceRepository invoiceRepository;

    public CustomerController(CustomerService customerService,
                              VehicleRepository vehicleRepository,
                              AppointmentRepository appointmentRepository,
                              ServiceJobRepository serviceJobRepository,
                              InvoiceRepository invoiceRepository) {
        this.customerService = customerService;
        this.vehicleRepository = vehicleRepository;
        this.appointmentRepository = appointmentRepository;
        this.serviceJobRepository = serviceJobRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String search,
                       @RequestParam(required = false) AccountStatus status,
                       @RequestParam(required = false) String city,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {
        Page<Customer> customers = customerService.searchCustomers(search, status, city,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        model.addAttribute("customers", customers);
        model.addAttribute("cities", customerService.getDistinctCities());
        model.addAttribute("statuses", AccountStatus.values());
        model.addAttribute("search", search);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedCity", city);
        return "customers/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new CustomerFormDto());
        model.addAttribute("statuses", AccountStatus.values());
        model.addAttribute("editMode", false);
        return "customers/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CustomerFormDto form,
                         BindingResult result,
                         RedirectAttributes ra,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("statuses", AccountStatus.values());
            model.addAttribute("editMode", false);
            return "customers/form";
        }
        try {
            Customer c = customerService.createCustomer(form);
            ra.addFlashAttribute("successMessage", "Customer " + c.getUser().getFullName() + " added successfully.");
            return "redirect:/customers/" + c.getId();
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("statuses", AccountStatus.values());
            model.addAttribute("editMode", false);
            return "customers/form";
        }
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Customer c = customerService.findById(id);
        model.addAttribute("customer", c);
        model.addAttribute("vehicles", vehicleRepository.findByCustomer_IdOrderByCreatedAtDesc(id));
        model.addAttribute("appointments", appointmentRepository.findByCustomer_IdOrderByAppointmentDateDescCreatedAtDesc(id));
        model.addAttribute("serviceJobs", serviceJobRepository.findByCustomer_IdOrderByCreatedAtDesc(id));
        model.addAttribute("invoices", invoiceRepository.findByCustomer_IdOrderByInvoiceDateDescCreatedAtDesc(id));
        return "customers/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Customer c = customerService.findById(id);
        CustomerFormDto form = new CustomerFormDto();
        form.setId(c.getId());
        form.setFullName(c.getUser().getFullName());
        form.setEmail(c.getUser().getEmail());
        form.setPhone(c.getUser().getPhone());
        form.setAddress(c.getAddress());
        form.setCity(c.getCity());
        form.setState(c.getState());
        form.setPincode(c.getPincode());
        form.setStatus(c.getUser().getStatus());
        model.addAttribute("form", form);
        model.addAttribute("statuses", AccountStatus.values());
        model.addAttribute("editMode", true);
        return "customers/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") CustomerFormDto form,
                         BindingResult result,
                         RedirectAttributes ra,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("statuses", AccountStatus.values());
            model.addAttribute("editMode", true);
            return "customers/form";
        }
        try {
            customerService.updateCustomer(id, form);
            ra.addFlashAttribute("successMessage", "Customer updated successfully.");
            return "redirect:/customers/" + id;
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("statuses", AccountStatus.values());
            model.addAttribute("editMode", true);
            return "customers/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            customerService.deleteCustomer(id);
            ra.addFlashAttribute("successMessage", "Customer deleted successfully.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customers";
    }
}
