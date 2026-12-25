package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.SparePart;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SparePartRepository extends JpaRepository<SparePart, Long> {
    Optional<SparePart> findByPartCodeIgnoreCase(String partCode);
    boolean existsByPartCodeIgnoreCase(String partCode);
    boolean existsByPartCodeIgnoreCaseAndIdNot(String partCode, Long id);

    @Query("SELECT p FROM SparePart p WHERE p.availableQuantity <= p.minStockLevel ORDER BY p.availableQuantity ASC")
    List<SparePart> findLowStockParts();

    @Query("SELECT COUNT(p) FROM SparePart p WHERE p.availableQuantity <= p.minStockLevel")
    long countLowStockParts();

    @Query("SELECT p FROM SparePart p WHERE " +
           "(:search IS NULL OR :search = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(p.partCode) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(p.manufacturer) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:category IS NULL OR :category = '' OR LOWER(p.category) = LOWER(:category)) " +
           "AND (:lowStockOnly = false OR p.availableQuantity <= p.minStockLevel)")
    Page<SparePart> searchParts(@Param("search") String search,
                                @Param("category") String category,
                                @Param("lowStockOnly") boolean lowStockOnly,
                                Pageable pageable);

    @Query("SELECT DISTINCT p.category FROM SparePart p ORDER BY p.category")
    List<String> findDistinctCategories();

    List<SparePart> findAllByOrderByNameAsc();
}
