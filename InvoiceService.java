package com.myproject.service;

import com.myproject.dto.InvoiceDTO;
import com.myproject.dto.PaymentRequestDTO;
import com.myproject.entity.*;
import com.myproject.exception.InvoiceNotFoundException;
import com.myproject.exception.PaymentNotFoundException;
import com.myproject.repository.InvoiceRepository;
import com.myproject.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    // Generate invoice for payment
    public InvoiceDTO generateInvoice(Payment payment, PaymentRequestDTO paymentRequest) {
        // Generate unique invoice number
        String invoiceNumber = generateInvoiceNumber();

        // Create invoice entity
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setPayment(payment);
        invoice.setUser(payment.getUser());
        invoice.setEvent(payment.getBooking().getEvent());
        invoice.setSubtotal(payment.getAmount());
        invoice.setTaxAmount(calculateTax(payment.getAmount()));
        invoice.setDiscountAmount(BigDecimal.ZERO); // Can be configured based on business rules
        invoice.setTotalAmount(
                calculateTotal(invoice.getSubtotal(), invoice.getTaxAmount(), invoice.getDiscountAmount()));
        invoice.setStatus(Invoice.InvoiceStatus.DRAFT);
        invoice.setDueDate(LocalDateTime.now().plusDays(30)); // 30 days due date

        // Set billing information
        if (paymentRequest.getBillingAddress() != null) {
            invoice.setBillingAddress(paymentRequest.getBillingAddress());
            invoice.setBillingCity(paymentRequest.getBillingCity());
            invoice.setBillingState(paymentRequest.getBillingState());
            invoice.setBillingZip(paymentRequest.getBillingZip());
            invoice.setBillingCountry(paymentRequest.getBillingCountry());
        }

        // Save invoice
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // Update payment with invoice number
        payment.setInvoiceNumber(invoiceNumber);
        paymentRepository.save(payment);

        return new InvoiceDTO(savedInvoice);
    }

    // Get invoice by ID
    public InvoiceDTO getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found with ID: " + id));
        return new InvoiceDTO(invoice);
    }

    // Get invoice by invoice number
    public InvoiceDTO getInvoiceByNumber(String invoiceNumber) {
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found with number: " + invoiceNumber));
        return new InvoiceDTO(invoice);
    }

    // Get invoice by payment ID
    public InvoiceDTO getInvoiceByPaymentId(Long paymentId) {
        Invoice invoice = invoiceRepository.findByPaymentId(paymentId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found for payment ID: " + paymentId));
        return new InvoiceDTO(invoice);
    }

    // Get all invoices for a user
    public List<InvoiceDTO> getInvoicesByUserId(Long userId) {
        List<Invoice> invoices = invoiceRepository.findActiveInvoicesByUserId(userId);
        return invoices.stream()
                .map(InvoiceDTO::new)
                .collect(Collectors.toList());
    }

    // Get all invoices by status
    public List<InvoiceDTO> getInvoicesByStatus(Invoice.InvoiceStatus status) {
        List<Invoice> invoices = invoiceRepository.findActiveInvoicesByStatus(status);
        return invoices.stream()
                .map(InvoiceDTO::new)
                .collect(Collectors.toList());
    }

    // Get all invoices
    public List<InvoiceDTO> getAllInvoices() {
        List<Invoice> invoices = invoiceRepository.findAllActiveInvoices();
        return invoices.stream()
                .map(InvoiceDTO::new)
                .collect(Collectors.toList());
    }

    // Update invoice status
    public InvoiceDTO updateInvoiceStatus(Payment payment, Invoice.InvoiceStatus status) {
        Invoice invoice = invoiceRepository.findByPaymentId(payment.getId())
                .orElseThrow(
                        () -> new InvoiceNotFoundException("Invoice not found for payment ID: " + payment.getId()));

        invoice.setStatus(status);
        Invoice updatedInvoice = invoiceRepository.save(invoice);

        return new InvoiceDTO(updatedInvoice);
    }

    // Update invoice
    public InvoiceDTO updateInvoice(Long id, InvoiceDTO invoiceDTO) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found with ID: " + id));

        // Update fields
        if (invoiceDTO.getBillingAddress() != null) {
            invoice.setBillingAddress(invoiceDTO.getBillingAddress());
        }
        if (invoiceDTO.getBillingCity() != null) {
            invoice.setBillingCity(invoiceDTO.getBillingCity());
        }
        if (invoiceDTO.getBillingState() != null) {
            invoice.setBillingState(invoiceDTO.getBillingState());
        }
        if (invoiceDTO.getBillingZip() != null) {
            invoice.setBillingZip(invoiceDTO.getBillingZip());
        }
        if (invoiceDTO.getBillingCountry() != null) {
            invoice.setBillingCountry(invoiceDTO.getBillingCountry());
        }
        if (invoiceDTO.getNotes() != null) {
            invoice.setNotes(invoiceDTO.getNotes());
        }

        Invoice updatedInvoice = invoiceRepository.save(invoice);
        return new InvoiceDTO(updatedInvoice);
    }

    // Delete invoice (soft delete for GDPR compliance)
    public void deleteInvoice(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found with ID: " + id));

        invoice.setDeleted(true);
        invoice.setDeletedAt(LocalDateTime.now());
        invoiceRepository.save(invoice);
    }

    // Get invoice statistics
    public long getInvoiceCountByStatus(Invoice.InvoiceStatus status) {
        return invoiceRepository.countByStatus(status);
    }

    public Double getTotalPaidInvoices() {
        return invoiceRepository.getTotalPaidInvoices();
    }

    // Generate PDF invoice (placeholder for actual PDF generation)
    public byte[] generateInvoicePDF(String invoiceNumber) {
        // This would integrate with a PDF library like iText or Apache PDFBox
        // For now, return a placeholder
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found with number: " + invoiceNumber));

        // TODO: Implement actual PDF generation
        String pdfContent = "Invoice: " + invoice.getInvoiceNumber() + "\n" +
                "Amount: " + invoice.getTotalAmount() + "\n" +
                "Date: " + invoice.getInvoiceDate();

        return pdfContent.getBytes();
    }

    // Calculate tax (placeholder - can be configured based on business rules)
    private BigDecimal calculateTax(BigDecimal amount) {
        // Example: 10% tax rate
        return amount.multiply(new BigDecimal("0.10"));
    }

    // Calculate total amount
    private BigDecimal calculateTotal(BigDecimal subtotal, BigDecimal taxAmount, BigDecimal discountAmount) {
        return subtotal.add(taxAmount).subtract(discountAmount);
    }

    // Generate unique invoice number
    private String generateInvoiceNumber() {
        return "INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase() +
                "-" + System.currentTimeMillis() % 10000;
    }
}
