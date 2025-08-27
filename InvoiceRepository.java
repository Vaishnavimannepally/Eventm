package com.myproject.repository;

import com.myproject.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    Optional<Invoice> findByPaymentId(Long paymentId);

    List<Invoice> findByUserId(Long userId);

    List<Invoice> findByStatus(Invoice.InvoiceStatus status);

    List<Invoice> findByEventId(Long eventId);

    @Query("SELECT i FROM Invoice i WHERE i.user.id = :userId AND i.isDeleted = false ORDER BY i.createdAt DESC")
    List<Invoice> findActiveInvoicesByUserId(@Param("userId") Long userId);

    @Query("SELECT i FROM Invoice i WHERE i.status = :status AND i.isDeleted = false ORDER BY i.createdAt DESC")
    List<Invoice> findActiveInvoicesByStatus(@Param("status") Invoice.InvoiceStatus status);

    @Query("SELECT i FROM Invoice i WHERE i.invoiceDate BETWEEN :startDate AND :endDate AND i.isDeleted = false ORDER BY i.invoiceDate DESC")
    List<Invoice> findInvoicesByDateRange(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT i FROM Invoice i WHERE i.isDeleted = false ORDER BY i.createdAt DESC")
    List<Invoice> findAllActiveInvoices();

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.status = :status AND i.isDeleted = false")
    long countByStatus(@Param("status") Invoice.InvoiceStatus status);

    @Query("SELECT SUM(i.totalAmount) FROM Invoice i WHERE i.status = 'PAID' AND i.isDeleted = false")
    Double getTotalPaidInvoices();
}
