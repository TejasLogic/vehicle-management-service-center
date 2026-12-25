package com.vehicle.servicecenter.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "customer_reviews", indexes = {
        @Index(name = "idx_reviews_rating", columnList = "rating"),
        @Index(name = "idx_reviews_category", columnList = "service_category_id")
})
public class CustomerReview extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_reviews_user"))
    private User user;

    @Column(name = "reviewer_name", nullable = false, length = 120)
    private String reviewerName;

    @Column(name = "vehicle_model", length = 120)
    private String vehicleModel;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "service_category_id", foreignKey = @ForeignKey(name = "fk_reviews_category"))
    private ServiceCategory serviceCategory;

    @Column(name = "rating", nullable = false)
    private Integer rating = 5;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "comment", nullable = false, columnDefinition = "TEXT")
    private String comment;

    @Column(name = "verified", nullable = false)
    private boolean verified = true;

    public CustomerReview() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getReviewerName() { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }

    public String getVehicleModel() { return vehicleModel; }
    public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }

    public ServiceCategory getServiceCategory() { return serviceCategory; }
    public void setServiceCategory(ServiceCategory serviceCategory) { this.serviceCategory = serviceCategory; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
}
