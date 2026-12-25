package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.Invoice;
import com.vehicle.servicecenter.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
    Optional<Invoice> findByServiceJob_Id(Long serviceJobId);
    boolean existsByServiceJob_Id(Long serviceJobId);
    List<Invoice> findTop5ByOrderByCreatedAtDesc();
    List<Invoice> findByCustomer_IdOrderByInvoiceDateDescCreatedAtDesc(Long customerId);
    List<Invoice> findByInvoiceDateBetweenOrderByInvoiceDateDesc(LocalDate start, LocalDate end);
    List<Invoice> findByPaymentStatusInOrderByInvoiceDateAsc(List<PaymentStatus> statuses);

    @Query("SELECT COALESCE(SUM(i.paidAmount), 0) FROM Invoice i WHERE i.paymentStatus <> com.vehicle.servicecenter.enums.PaymentStatus.REFUNDED")
    BigDecimal sumTotalRevenueCollected();

    @Query("SELECT COALESCE(SUM(i.grandTotal - i.paidAmount), 0) FROM Invoice i WHERE i.paymentStatus IN (com.vehicle.servicecenter.enums.PaymentStatus.UNPAID, com.vehicle.servicecenter.enums.PaymentStatus.PARTIALLY_PAID)")
    BigDecimal sumPendingPayments();

    @Query("SELECT COALESCE(SUM(i.grandTotal), 0) FROM Invoice i WHERE i.invoiceDate BETWEEN :start AND :end AND i.paymentStatus <> com.vehicle.servicecenter.enums.PaymentStatus.REFUNDED")
    BigDecimal sumBilledBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT i FROM Invoice i JOIN i.customer c JOIN c.user u JOIN i.vehicle v WHERE " +
           "(:search IS NULL OR :search = '' OR LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(v.registrationNumber) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:status IS NULL OR i.paymentStatus = :status) " +
           "AND (:customerId IS NULL OR c.id = :customerId)")
    Page<Invoice> searchInvoices(@Param("search") String search,
                                 @Param("status") PaymentStatus status,
                                 @Param("customerId") Long customerId,
                                 Pageable pageable);
}
