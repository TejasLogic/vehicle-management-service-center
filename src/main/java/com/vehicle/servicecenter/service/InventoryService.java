package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.dto.SparePartFormDto;
import com.vehicle.servicecenter.entity.InventoryTransaction;
import com.vehicle.servicecenter.entity.SparePart;
import com.vehicle.servicecenter.entity.Supplier;
import com.vehicle.servicecenter.entity.User;
import com.vehicle.servicecenter.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface InventoryService {
    Page<SparePart> searchParts(String search, String category, boolean lowStockOnly, Pageable pageable);
    List<SparePart> findAllParts();
    List<SparePart> findLowStockParts();
    List<String> getDistinctCategories();
    SparePart findPartById(Long id);
    SparePart createPart(SparePartFormDto dto, User actor);
    SparePart updatePart(Long id, SparePartFormDto dto);
    void deletePart(Long id);
    SparePart adjustStock(Long partId, TransactionType type, int quantity, BigDecimal unitPrice, String referenceCode, String remarks, User actor);
    Page<InventoryTransaction> getTransactions(Pageable pageable);
    List<InventoryTransaction> getPartTransactions(Long partId);
    List<Supplier> findAllSuppliers();
    Supplier saveSupplier(Supplier supplier);
    void deleteSupplier(Long id);
}
