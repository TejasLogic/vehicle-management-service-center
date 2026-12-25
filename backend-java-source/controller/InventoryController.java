package com.vehicle.servicecenter.controller;

import com.vehicle.servicecenter.dto.SparePartFormDto;
import com.vehicle.servicecenter.entity.SparePart;
import com.vehicle.servicecenter.entity.Supplier;
import com.vehicle.servicecenter.enums.TransactionType;
import com.vehicle.servicecenter.exception.BusinessException;
import com.vehicle.servicecenter.security.SecurityService;
import com.vehicle.servicecenter.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;
    private final SecurityService securityService;

    public InventoryController(InventoryService inventoryService, SecurityService securityService) {
        this.inventoryService = inventoryService;
        this.securityService = securityService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String search,
                       @RequestParam(required = false) String category,
                       @RequestParam(defaultValue = "false") boolean lowStock,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "12") int size,
                       Model model) {
        Page<SparePart> parts = inventoryService.searchParts(search, category, lowStock,
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name")));
        var allParts = inventoryService.findAllParts();
        var lowStockList = inventoryService.findLowStockParts();
        BigDecimal totalInventoryValue = allParts.stream()
                .map(p -> p.getSellingPrice().multiply(BigDecimal.valueOf(p.getAvailableQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalUnits = allParts.stream().mapToInt(SparePart::getAvailableQuantity).sum();

        model.addAttribute("parts", parts);
        model.addAttribute("categories", inventoryService.getDistinctCategories());
        model.addAttribute("lowStockCount", lowStockList.size());
        model.addAttribute("lowStockList", lowStockList);
        model.addAttribute("totalSkus", allParts.size());
        model.addAttribute("healthyStockCount", Math.max(0, allParts.size() - lowStockList.size()));
        model.addAttribute("totalUnits", totalUnits);
        model.addAttribute("totalInventoryValue", totalInventoryValue);
        model.addAttribute("search", search);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("lowStockOnly", lowStock);
        model.addAttribute("transactions", inventoryService.getTransactions(PageRequest.of(0, 15)).getContent());
        return "inventory/list";
    }

    @GetMapping("/parts/new")
    public String createForm(Model model) {
        model.addAttribute("form", new SparePartFormDto());
        model.addAttribute("suppliers", inventoryService.findAllSuppliers());
        model.addAttribute("editMode", false);
        return "inventory/form";
    }

    @PostMapping("/parts")
    public String create(@Valid @ModelAttribute("form") SparePartFormDto form,
                         BindingResult result,
                         RedirectAttributes ra,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("suppliers", inventoryService.findAllSuppliers());
            model.addAttribute("editMode", false);
            return "inventory/form";
        }
        try {
            SparePart part = inventoryService.createPart(form, securityService.getCurrentUser());
            ra.addFlashAttribute("successMessage", "Spare part " + part.getName() + " added.");
            return "redirect:/inventory";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("suppliers", inventoryService.findAllSuppliers());
            model.addAttribute("editMode", false);
            return "inventory/form";
        }
    }

    @GetMapping("/parts/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        SparePart p = inventoryService.findPartById(id);
        SparePartFormDto form = new SparePartFormDto();
        form.setId(p.getId());
        form.setPartCode(p.getPartCode());
        form.setName(p.getName());
        form.setCategory(p.getCategory());
        form.setDescription(p.getDescription());
        form.setManufacturer(p.getManufacturer());
        form.setSupplierId(p.getSupplier() != null ? p.getSupplier().getId() : null);
        form.setPurchasePrice(p.getPurchasePrice());
        form.setSellingPrice(p.getSellingPrice());
        form.setAvailableQuantity(p.getAvailableQuantity());
        form.setMinStockLevel(p.getMinStockLevel());
        model.addAttribute("form", form);
        model.addAttribute("suppliers", inventoryService.findAllSuppliers());
        model.addAttribute("partTransactions", inventoryService.getPartTransactions(id));
        model.addAttribute("editMode", true);
        return "inventory/form";
    }

    @PostMapping("/parts/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") SparePartFormDto form,
                         BindingResult result,
                         RedirectAttributes ra,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("suppliers", inventoryService.findAllSuppliers());
            model.addAttribute("editMode", true);
            return "inventory/form";
        }
        try {
            inventoryService.updatePart(id, form);
            ra.addFlashAttribute("successMessage", "Spare part updated successfully.");
            return "redirect:/inventory";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("suppliers", inventoryService.findAllSuppliers());
            model.addAttribute("editMode", true);
            return "inventory/form";
        }
    }

    @PostMapping("/parts/{id}/stock")
    public String adjustStock(@PathVariable Long id,
                              @RequestParam TransactionType type,
                              @RequestParam int quantity,
                              @RequestParam(required = false) BigDecimal unitPrice,
                              @RequestParam(required = false) String referenceCode,
                              @RequestParam(required = false) String remarks,
                              RedirectAttributes ra) {
        try {
            inventoryService.adjustStock(id, type, quantity, unitPrice, referenceCode, remarks, securityService.getCurrentUser());
            ra.addFlashAttribute("successMessage", "Stock updated and transaction logged.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/inventory";
    }

    @PostMapping("/parts/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            inventoryService.deletePart(id);
            ra.addFlashAttribute("successMessage", "Spare part deleted.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/inventory";
    }

    @GetMapping("/suppliers")
    public String suppliers(Model model) {
        model.addAttribute("suppliers", inventoryService.findAllSuppliers());
        model.addAttribute("supplierForm", new Supplier());
        return "inventory/suppliers";
    }

    @PostMapping("/suppliers")
    public String saveSupplier(@ModelAttribute Supplier supplier, RedirectAttributes ra) {
        inventoryService.saveSupplier(supplier);
        ra.addFlashAttribute("successMessage", "Supplier saved successfully.");
        return "redirect:/inventory/suppliers";
    }

    @PostMapping("/suppliers/{id}/delete")
    public String deleteSupplier(@PathVariable Long id, RedirectAttributes ra) {
        try {
            inventoryService.deleteSupplier(id);
            ra.addFlashAttribute("successMessage", "Supplier removed.");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", "Cannot delete supplier linked to spare parts.");
        }
        return "redirect:/inventory/suppliers";
    }
}
