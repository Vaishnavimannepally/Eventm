package com.myproject.controller;

import com.myproject.dto.PaymentDTO;
import com.myproject.dto.PaymentRequestDTO;
import com.myproject.entity.Payment;
import com.myproject.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // Create: Record payment with reference ID
    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<PaymentDTO> createPayment(@Valid @RequestBody PaymentRequestDTO paymentRequest) {
        try {
            PaymentDTO payment = paymentService.createPayment(paymentRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(payment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Read: Get payment by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<PaymentDTO> getPaymentById(@PathVariable Long id) {
        try {
            PaymentDTO payment = paymentService.getPaymentById(id);
            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Read: Get payment by reference ID
    @GetMapping("/reference/{referenceId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<PaymentDTO> getPaymentByReferenceId(@PathVariable String referenceId) {
        try {
            PaymentDTO payment = paymentService.getPaymentByReferenceId(referenceId);
            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Read: Get all payments for a user
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<PaymentDTO>> getPaymentsByUserId(@PathVariable Long userId) {
        try {
            List<PaymentDTO> payments = paymentService.getPaymentsByUserId(userId);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Read: Get all payments by status
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PaymentDTO>> getPaymentsByStatus(@PathVariable Payment.PaymentStatus status) {
        try {
            List<PaymentDTO> payments = paymentService.getPaymentsByStatus(status);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Read: Get all payments (Admin only)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PaymentDTO>> getAllPayments() {
        try {
            List<PaymentDTO> payments = paymentService.getAllPayments();
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Update: Process payment success
    @PutMapping("/{referenceId}/success")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentDTO> processPaymentSuccess(
            @PathVariable String referenceId,
            @RequestParam String gatewayTransactionId) {
        try {
            PaymentDTO payment = paymentService.processPaymentSuccess(referenceId, gatewayTransactionId);
            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Update: Process payment failure
    @PutMapping("/{referenceId}/failure")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentDTO> processPaymentFailure(
            @PathVariable String referenceId,
            @RequestParam String failureReason) {
        try {
            PaymentDTO payment = paymentService.processPaymentFailure(referenceId, failureReason);
            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Update: Process refund
    @PutMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentDTO> processRefund(
            @PathVariable Long id,
            @RequestParam BigDecimal refundAmount,
            @RequestParam String refundReason) {
        try {
            PaymentDTO payment = paymentService.processRefund(id, refundAmount, refundReason);
            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Delete: Soft delete payment (GDPR compliance)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePayment(@PathVariable Long id) {
        try {
            paymentService.deletePayment(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Get payment statistics
    @GetMapping("/statistics/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> getPaymentCountByStatus(@PathVariable Payment.PaymentStatus status) {
        try {
            long count = paymentService.getPaymentCountByStatus(status);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/statistics/total-successful")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Double> getTotalSuccessfulPayments() {
        try {
            Double total = paymentService.getTotalSuccessfulPayments();
            return ResponseEntity.ok(total);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
