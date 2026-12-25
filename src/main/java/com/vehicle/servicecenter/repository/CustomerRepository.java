package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.enums.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUser_Id(Long userId);
    Optional<Customer> findByUser_EmailIgnoreCase(String email);
    Optional<Customer> findByCustomerCode(String customerCode);
    List<Customer> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT c FROM Customer c JOIN c.user u WHERE " +
           "(:search IS NULL OR :search = '' OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.phone) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(c.city) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(c.customerCode) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:status IS NULL OR u.status = :status) " +
           "AND (:city IS NULL OR :city = '' OR LOWER(c.city) = LOWER(:city))")
    Page<Customer> searchCustomers(@Param("search") String search,
                                   @Param("status") AccountStatus status,
                                   @Param("city") String city,
                                   Pageable pageable);

    @Query("SELECT DISTINCT c.city FROM Customer c WHERE c.city IS NOT NULL AND c.city <> '' ORDER BY c.city")
    List<String> findDistinctCities();
}
