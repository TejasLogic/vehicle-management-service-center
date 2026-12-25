package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByRegistrationNumberIgnoreCase(String registrationNumber);
    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);
    boolean existsByRegistrationNumberIgnoreCaseAndIdNot(String registrationNumber, Long id);
    List<Vehicle> findByCustomer_IdOrderByCreatedAtDesc(Long customerId);
    long countByCustomer_Id(Long customerId);

    @Query("SELECT v FROM Vehicle v JOIN v.customer c JOIN c.user u WHERE " +
           "(:search IS NULL OR :search = '' OR LOWER(v.registrationNumber) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(v.brand) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(v.model) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:customerId IS NULL OR c.id = :customerId)")
    Page<Vehicle> searchVehicles(@Param("search") String search,
                                 @Param("customerId") Long customerId,
                                 Pageable pageable);
}
