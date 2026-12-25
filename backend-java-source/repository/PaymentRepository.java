package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByInvoice_IdOrderByPaymentDateDesc(Long invoiceId);
    List<Payment> findTop10ByOrderByPaymentDateDesc();

    @Query("SELECT COALESCE(SUM(CASE WHEN p.refund = true THEN -p.amount ELSE p.amount END), 0) " +
           "FROM Payment p WHERE p.paymentDate BETWEEN :start AND :end")
    BigDecimal sumNetPaymentsBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COALESCE(SUM(CASE WHEN p.refund = true THEN -p.amount ELSE p.amount END), 0) FROM Payment p")
    BigDecimal sumTotalNetPayments();

    List<Payment> findByPaymentDateBetweenOrderByPaymentDateDesc(LocalDateTime start, LocalDateTime end);
}
