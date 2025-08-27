package com.myproject.service;

import com.myproject.dto.PaymentDTO;
import com.myproject.dto.PaymentRequestDTO;
import com.myproject.entity.Booking;
import com.myproject.entity.Payment;
import com.myproject.entity.User;
import com.myproject.exception.BookingNotFoundException;
import com.myproject.exception.UserNotFoundException;
import com.myproject.repository.BookingRepository;
import com.myproject.repository.PaymentRepository;
import com.myproject.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private InvoiceService invoiceService;

    @InjectMocks
    private PaymentService paymentService;

    private User testUser;
    private Booking testBooking;
    private PaymentRequestDTO paymentRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);

        testBooking = new Booking();
        testBooking.setId(1L);

        paymentRequest = new PaymentRequestDTO();
        paymentRequest.setBookingId(1L);
        paymentRequest.setUserId(1L);
        paymentRequest.setAmount(new BigDecimal("99.99"));
        paymentRequest.setMethod(Payment.PaymentMethod.CREDIT_CARD);
        paymentRequest.setGatewayTransactionId("TXN123456789");
    }

    @Test
    void createPayment_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(testBooking));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            payment.setId(1L);
            payment.setReferenceId("PAY-TEST123-1234");
            return payment;
        });

        // Act
        PaymentDTO result = paymentService.createPayment(paymentRequest);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertNotNull(result.getReferenceId());
        assertEquals(Payment.PaymentStatus.PENDING, result.getStatus());
        assertEquals(new BigDecimal("99.99"), result.getAmount());
        assertEquals(Payment.PaymentMethod.CREDIT_CARD, result.getMethod());

        verify(userRepository).findById(1L);
        verify(bookingRepository).findById(1L);
        verify(paymentRepository).save(any(Payment.class));
        verify(invoiceService).generateInvoice(any(Payment.class), eq(paymentRequest));
    }

    @Test
    void createPayment_UserNotFound() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> {
            paymentService.createPayment(paymentRequest);
        });

        verify(userRepository).findById(1L);
        verify(bookingRepository, never()).findById(any());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void createPayment_BookingNotFound() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BookingNotFoundException.class, () -> {
            paymentService.createPayment(paymentRequest);
        });

        verify(userRepository).findById(1L);
        verify(bookingRepository).findById(1L);
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void generateReferenceId_Unique() {
        // Act
        String referenceId1 = paymentService.generateReferenceId();
        String referenceId2 = paymentService.generateReferenceId();

        // Assert
        assertNotNull(referenceId1);
        assertNotNull(referenceId2);
        assertNotEquals(referenceId1, referenceId2);
        assertTrue(referenceId1.startsWith("PAY-"));
        assertTrue(referenceId2.startsWith("PAY-"));
    }
}
