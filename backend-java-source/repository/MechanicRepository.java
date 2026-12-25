package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.Mechanic;
import com.vehicle.servicecenter.enums.AccountStatus;
import com.vehicle.servicecenter.enums.AvailabilityStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MechanicRepository extends JpaRepository<Mechanic, Long> {
    Optional<Mechanic> findByUser_Id(Long userId);
    Optional<Mechanic> findByUser_EmailIgnoreCase(String email);
    List<Mechanic> findByUser_StatusOrderByUser_FullNameAsc(AccountStatus status);
    List<Mechanic> findByUser_StatusAndAvailabilityStatusNotOrderByUser_FullNameAsc(AccountStatus status, AvailabilityStatus availability);

    @Query("SELECT m FROM Mechanic m JOIN m.user u WHERE " +
           "(:search IS NULL OR :search = '' OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(m.specialization) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(m.mechanicCode) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:status IS NULL OR u.status = :status)")
    Page<Mechanic> searchMechanics(@Param("search") String search,
                                   @Param("status") AccountStatus status,
                                   Pageable pageable);
}
