package com.myproject.repository;

import com.myproject.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

        Optional<Payment> findByReferenceId(String referenceId);

        Optional<Payment> findByGatewayTransactionId(String gatewayTransactionId);

        List<Payment> findByUserId(Long userId);

        List<Payment> findByStatus(Payment.PaymentStatus status);

        List<Payment> findByBookingId(Long bookingId);

        @Query("SELECT p FROM Payment p WHERE p.user.id = :userId AND p.isDeleted = false ORDER BY p.createdAt DESC")
        List<Payment> findActivePaymentsByUserId(@Param("userId") Long userId);

        @Query("SELECT p FROM Payment p WHERE p.status = :status AND p.isDeleted = false ORDER BY p.createdAt DESC")
        List<Payment> findActivePaymentsByStatus(@Param("status") Payment.PaymentStatus status);

        @Query("SELECT p FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate AND p.isDeleted = false ORDER BY p.createdAt DESC")
        List<Payment> findPaymentsByDateRange(@Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        @Query("SELECT p FROM Payment p WHERE p.isDeleted = false ORDER BY p.createdAt DESC")
        List<Payment> findAllActivePayments();

        @Query("SELECT COUNT(p) FROM Payment p WHERE p.status = :status AND p.isDeleted = false")
        long countByStatus(@Param("status") Payment.PaymentStatus status);

        @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'SUCCESS' AND p.isDeleted = false")
        Double getTotalSuccessfulPayments();

        // Sum amount by event organizer ID and status
        @Query("SELECT SUM(p.amount) FROM Payment p JOIN p.booking b JOIN b.event e " +
                        "WHERE e.organizer.id = :organizerId AND p.status = :status AND p.isDeleted = false")
        BigDecimal sumAmountByEventOrganizerIdAndStatus(@Param("organizerId") Long organizerId,
                        @Param("status") Payment.PaymentStatus status);

        // Sum amount by event organizer ID, status and date range
        @Query("SELECT SUM(p.amount) FROM Payment p JOIN p.booking b JOIN b.event e " +
                        "WHERE e.organizer.id = :organizerId AND p.status = :status AND p.isDeleted = false " +
                        "AND p.paymentDate BETWEEN :startDate AND :endDate")
        BigDecimal sumAmountByEventOrganizerIdAndStatusAndDateBetween(@Param("organizerId") Long organizerId,
                        @Param("status") Payment.PaymentStatus status,
                        @Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        // Find monthly revenue by organizer ID
        @Query("SELECT FUNCTION('DATE_FORMAT', p.paymentDate, '%M'), SUM(p.amount) FROM Payment p " +
                        "JOIN p.booking b JOIN b.event e WHERE e.organizer.id = :organizerId " +
                        "AND p.status = 'SUCCESS' AND p.isDeleted = false " +
                        "GROUP BY FUNCTION('DATE_FORMAT', p.paymentDate, '%M') ORDER BY p.paymentDate")
        List<Object[]> findMonthlyRevenueByOrganizerId(@Param("organizerId") Long organizerId);
}
