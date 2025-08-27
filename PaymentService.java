package com.myproject.service;

import com.myproject.dto.PaymentDTO;
import com.myproject.dto.PaymentRequestDTO;
import com.myproject.entity.Booking;
import com.myproject.entity.Invoice;
import com.myproject.entity.Payment;
import com.myproject.entity.User;
import com.myproject.exception.BookingNotFoundException;
import com.myproject.exception.PaymentNotFoundException;
import com.myproject.exception.UserNotFoundException;
import com.myproject.repository.BookingRepository;
import com.myproject.repository.PaymentRepository;
import com.myproject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private InvoiceService invoiceService;

    // Create: Record payment with reference ID
    public PaymentDTO createPayment(PaymentRequestDTO paymentRequest) {
        // Validate user exists
        User user = userRepository.findById(paymentRequest.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + paymentRequest.getUserId()));

        // Validate booking exists
        Booking booking = bookingRepository.findById(paymentRequest.getBookingId())
                .orElseThrow(() -> new BookingNotFoundException(
                        "Booking not found with ID: " + paymentRequest.getBookingId()));

        // Generate unique reference ID
        String referenceId = generateReferenceId();

        // Create payment entity
        Payment payment = new Payment();
        payment.setReferenceId(referenceId);
        payment.setUser(user);
        payment.setBooking(booking);
        payment.setAmount(paymentRequest.getAmount());
        payment.setMethod(paymentRequest.getMethod());
        payment.setGatewayTransactionId(paymentRequest.getGatewayTransactionId());
        payment.setStatus(Payment.PaymentStatus.PENDING);

        // Save payment
        Payment savedPayment = paymentRepository.save(payment);

        // Generate invoice
        invoiceService.generateInvoice(savedPayment, paymentRequest);

        return new PaymentDTO(savedPayment);
    }

    // Read: Get payment by ID
    public PaymentDTO getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + id));
        return new PaymentDTO(payment);
    }

    // Read: Get payment by reference ID
    public PaymentDTO getPaymentByReferenceId(String referenceId) {
        Payment payment = paymentRepository.findByReferenceId(referenceId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with reference ID: " + referenceId));
        return new PaymentDTO(payment);
    }

    // Read: Get all payments for a user
    public List<PaymentDTO> getPaymentsByUserId(Long userId) {
        List<Payment> payments = paymentRepository.findActivePaymentsByUserId(userId);
        return payments.stream()
                .map(PaymentDTO::new)
                .collect(Collectors.toList());
    }

    // Read: Get all payments by status
    public List<PaymentDTO> getPaymentsByStatus(Payment.PaymentStatus status) {
        List<Payment> payments = paymentRepository.findActivePaymentsByStatus(status);
        return payments.stream()
                .map(PaymentDTO::new)
                .collect(Collectors.toList());
    }

    // Read: Get all payments
    public List<PaymentDTO> getAllPayments() {
        List<Payment> payments = paymentRepository.findAllActivePayments();
        return payments.stream()
                .map(PaymentDTO::new)
                .collect(Collectors.toList());
    }

    // Update: Process payment success
    public PaymentDTO processPaymentSuccess(String referenceId, String gatewayTransactionId) {
        Payment payment = paymentRepository.findByReferenceId(referenceId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with reference ID: " + referenceId));

        payment.setStatus(Payment.PaymentStatus.SUCCESS);
        payment.setGatewayTransactionId(gatewayTransactionId);
        payment.setPaymentDate(LocalDateTime.now());

        Payment updatedPayment = paymentRepository.save(payment);

        // Update invoice status
        invoiceService.updateInvoiceStatus(updatedPayment, Invoice.InvoiceStatus.PAID);

        return new PaymentDTO(updatedPayment);
    }

    // Update: Process payment failure
    public PaymentDTO processPaymentFailure(String referenceId, String failureReason) {
        Payment payment = paymentRepository.findByReferenceId(referenceId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with reference ID: " + referenceId));

        payment.setStatus(Payment.PaymentStatus.FAILED);

        Payment updatedPayment = paymentRepository.save(payment);
        return new PaymentDTO(updatedPayment);
    }

    // Update: Mark as refunded
    public PaymentDTO processRefund(Long paymentId, BigDecimal refundAmount, String refundReason) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + paymentId));

        if (payment.getStatus() != Payment.PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Payment must be successful to process refund");
        }

        if (refundAmount.compareTo(payment.getAmount()) > 0) {
            throw new IllegalArgumentException("Refund amount cannot exceed payment amount");
        }

        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        payment.setRefundAmount(refundAmount);
        payment.setRefundReason(refundReason);
        payment.setRefundDate(LocalDateTime.now());

        Payment updatedPayment = paymentRepository.save(payment);

        // Update invoice status
        invoiceService.updateInvoiceStatus(updatedPayment, Invoice.InvoiceStatus.CANCELLED);

        return new PaymentDTO(updatedPayment);
    }

    // Delete: Soft delete payment (GDPR compliance)
    public void deletePayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + paymentId));

        payment.setDeleted(true);
        payment.setDeletedAt(LocalDateTime.now());
        paymentRepository.save(payment);
    }

    // Get payment statistics
    public long getPaymentCountByStatus(Payment.PaymentStatus status) {
        return paymentRepository.countByStatus(status);
    }

    public Double getTotalSuccessfulPayments() {
        return paymentRepository.getTotalSuccessfulPayments();
    }

    // Generate unique reference ID
    public String generateReferenceId() {
        return "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase() +
                "-" + System.currentTimeMillis() % 10000;
    }
}
