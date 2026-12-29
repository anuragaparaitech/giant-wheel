package com.giantwheel.api.modules.payment.repository;

import com.giantwheel.api.modules.payment.entity.Payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);

    Optional<Payment> findByTransactionId(String transactionId);

    Optional<Payment> findByParticipationId(Long participationId);

    Optional<Payment> findByParticipationIdAndPaymentStatus(
            Long participationId, String paymentStatus);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.razorpayOrderId = :orderId")
    Optional<Payment> findByRazorpayOrderIdForUpdate(
            @Param("orderId") String orderId);
}
