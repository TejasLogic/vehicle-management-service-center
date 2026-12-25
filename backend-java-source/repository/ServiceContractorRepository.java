package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.ServiceContractor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ServiceContractorRepository extends JpaRepository<ServiceContractor, Long> {
    List<ServiceContractor> findAllByOrderByRatingDescCompanyNameAsc();
    List<ServiceContractor> findTop4ByOrderByRatingDesc();

    @Query("SELECT c FROM ServiceContractor c WHERE " +
           "(:specialty IS NULL OR :specialty = '' OR LOWER(c.specialty) = LOWER(:specialty)) " +
           "AND (:city IS NULL OR :city = '' OR LOWER(c.city) = LOWER(:city)) " +
           "AND (:search IS NULL OR :search = '' OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(c.contactPerson) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(c.specialty) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY c.rating DESC, c.completedJobs DESC")
    List<ServiceContractor> searchContractors(@Param("search") String search,
                                              @Param("specialty") String specialty,
                                              @Param("city") String city);

    @Query("SELECT DISTINCT c.specialty FROM ServiceContractor c ORDER BY c.specialty")
    List<String> findDistinctSpecialties();

    @Query("SELECT DISTINCT c.city FROM ServiceContractor c ORDER BY c.city")
    List<String> findDistinctCities();
}
