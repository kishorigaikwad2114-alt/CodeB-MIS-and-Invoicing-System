package com.codeb.ims.controller;

import com.codeb.ims.dto.PaymentRequest;
import com.codeb.ims.model.Estimate;
import com.codeb.ims.model.Invoice;
import com.codeb.ims.model.Payment;
import com.codeb.ims.repository.EstimateRepository;
import com.codeb.ims.repository.InvoiceRepository;
import com.codeb.ims.repository.PaymentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentRepository paymentRepository;
    private final EstimateRepository estimateRepository;
    private final InvoiceRepository invoiceRepository;

    public PaymentController(
            PaymentRepository paymentRepository,
            EstimateRepository estimateRepository,
            InvoiceRepository invoiceRepository) {
        this.paymentRepository = paymentRepository;
        this.estimateRepository = estimateRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @GetMapping("/estimates/{estimateId}")
    public List<Payment> getEstimatePayments(@PathVariable Long estimateId) {
        return paymentRepository.findByEstimateIdAndStatusIgnoreCaseOrderByPaymentDateAsc(
                estimateId, "RECORDED");
    }

    @GetMapping("/{id}")
    public Payment getPaymentById(@PathVariable Long id) {
        return paymentRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found."));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Payment createPayment(@Valid @RequestBody PaymentRequest request) {
        if ((request.invoiceId() == null) == (request.estimateId() == null)) {
            throw badRequest("Select exactly one invoice or estimate for this payment.");
        }

        Payment payment = new Payment();
        payment.setAmount(request.amount());
        payment.setPaymentDate(request.paymentDate());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setReferenceNumber(request.referenceNumber());
        payment.setStatus("RECORDED");

        if (request.invoiceId() != null) {
            Invoice invoice = activeInvoice(request.invoiceId());
            payment.setInvoiceId(invoice.getInvoiceId());
            payment.setEstimateId(invoice.getEstimateId());
            ensurePaymentWithinBalance(
                    invoice.getAmountPayable(),
                    paymentRepository.sumRecordedByInvoiceId(invoice.getInvoiceId()),
                    request.amount());
        } else {
            Estimate estimate = activeEstimate(request.estimateId());
            if (invoiceRepository.findActiveByEstimateId(estimate.getEstimateId()).isPresent()) {
                throw badRequest("Record further payments against the generated invoice.");
            }
            payment.setEstimateId(estimate.getEstimateId());
            ensurePaymentWithinBalance(
                    estimateAmount(estimate),
                    paymentRepository.sumRecordedByEstimateId(estimate.getEstimateId()),
                    request.amount());
        }

        Payment saved = paymentRepository.save(payment);
        if (saved.getInvoiceId() != null) {
            refreshInvoiceAmounts(saved.getInvoiceId());
        }
        return saved;
    }

    @PutMapping("/{id}")
    @Transactional
    public Payment updatePayment(@PathVariable Long id, @Valid @RequestBody PaymentRequest request) {
        Payment payment = paymentRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found."));
        if (request.invoiceId() != null && !request.invoiceId().equals(payment.getInvoiceId())) {
            throw badRequest("A payment cannot be moved to another invoice.");
        }
        if (request.estimateId() != null && !request.estimateId().equals(payment.getEstimateId())) {
            throw badRequest("A payment cannot be moved to another estimate.");
        }

        String nextStatus = request.status() == null
                ? payment.getStatus().toUpperCase(Locale.ROOT)
                : request.status().trim().toUpperCase(Locale.ROOT);
        if (!nextStatus.equals("RECORDED") && !nextStatus.equals("CANCELLED")) {
            throw badRequest("Payment status must be RECORDED or CANCELLED.");
        }

        Long invoiceId = payment.getInvoiceId();
        Long estimateId = payment.getEstimateId();
        BigDecimal priorRecordedAmount = "RECORDED".equalsIgnoreCase(payment.getStatus())
                ? payment.getAmount() : BigDecimal.ZERO;
        BigDecimal existingTotal;
        BigDecimal limit;
        if (invoiceId != null) {
            Invoice invoice = activeInvoice(invoiceId);
            existingTotal = paymentRepository.sumRecordedByInvoiceId(invoiceId);
            limit = invoice.getAmountPayable();
        } else {
            Estimate estimate = activeEstimate(estimateId);
            existingTotal = paymentRepository.sumRecordedByEstimateId(estimateId);
            limit = estimateAmount(estimate);
        }
        BigDecimal adjustedTotal = existingTotal.subtract(priorRecordedAmount);
        if ("RECORDED".equals(nextStatus)) {
            ensurePaymentWithinBalance(limit, adjustedTotal, request.amount());
        }

        payment.setAmount(request.amount());
        payment.setPaymentDate(request.paymentDate());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setReferenceNumber(request.referenceNumber());
        payment.setStatus(nextStatus);
        Payment saved = paymentRepository.save(payment);
        if (invoiceId != null) {
            refreshInvoiceAmounts(invoiceId);
        }
        return saved;
    }

    @DeleteMapping("/{id}")
    @Transactional
    public void deletePayment(@PathVariable Long id) {
        Payment payment = paymentRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found."));
        Long invoiceId = payment.getInvoiceId();
        paymentRepository.delete(payment);
        if (invoiceId != null) {
            refreshInvoiceAmounts(invoiceId);
        }
    }

    private Invoice activeInvoice(Long invoiceId) {
        Invoice invoice = invoiceRepository.findForUpdateByInvoiceId(invoiceId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found."));
        if (!invoice.isActive()) {
            throw badRequest("Payments cannot be recorded against an inactive invoice.");
        }
        return invoice;
    }

    private Estimate activeEstimate(Long estimateId) {
        Estimate estimate = estimateRepository.findForUpdateByEstimateId(estimateId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estimate not found."));
        if (!estimate.isActive()) {
            throw badRequest("Payments cannot be recorded against an inactive estimate.");
        }
        return estimate;
    }

    private BigDecimal estimateAmount(Estimate estimate) {
        BigDecimal amount = estimate.getTotalCost() != null
                ? estimate.getTotalCost() : estimate.getTotalAmount();
        if (amount == null || amount.signum() <= 0) {
            throw badRequest("The estimate does not have a payable amount.");
        }
        return amount;
    }

    private void ensurePaymentWithinBalance(BigDecimal amountPayable, BigDecimal alreadyPaid, BigDecimal amount) {
        if (amountPayable == null || alreadyPaid.add(amount).compareTo(amountPayable) > 0) {
            throw badRequest("Payment exceeds the remaining amount payable.");
        }
    }

    private void refreshInvoiceAmounts(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found."));
        BigDecimal paid = paymentRepository.sumRecordedByInvoiceId(invoiceId);
        BigDecimal payable = invoice.getAmountPayable();
        BigDecimal balance = payable.subtract(paid).max(BigDecimal.ZERO);
        invoice.setAmountPaid(paid);
        invoice.setBalance(balance);
        invoice.setStatus(balance.signum() == 0 ? "PAID" : paid.signum() > 0 ? "PARTIAL" : "UNPAID");
        invoice.setDateOfPayment(paymentRepository
                .findByInvoiceIdAndStatusIgnoreCaseOrderByPaymentDateAsc(invoiceId, "RECORDED")
                .stream()
                .map(Payment::getPaymentDate)
                .filter(date -> date != null)
                .max(LocalDate::compareTo)
                .map(LocalDate::atStartOfDay)
                .orElse(null));
        invoiceRepository.save(invoice);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
