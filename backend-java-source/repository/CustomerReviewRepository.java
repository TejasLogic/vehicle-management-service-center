package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.CustomerReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CustomerReviewRepository extends JpaRepository<CustomerReview, Long> {
    List<CustomerReview> findAllByOrderByCreatedAtDesc();
    List<CustomerReview> findTop6ByOrderByCreatedAtDesc();
    List<CustomerReview> findByServiceCategory_IdOrderByCreatedAtDesc(Long categoryId);
    long countByRating(Integer rating);

    @Query("SELECT COALESCE(AVG(r.rating), 0) FROM CustomerReview r")
    Double findAverageRating();
}
