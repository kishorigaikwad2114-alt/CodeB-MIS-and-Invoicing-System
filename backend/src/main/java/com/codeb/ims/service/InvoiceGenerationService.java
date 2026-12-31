package com.codeb.ims.service;

import com.codeb.ims.dto.InvoiceGenerationRequest;
import com.codeb.ims.model.*;
import com.codeb.ims.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class InvoiceGenerationService {
    private final EstimateRepository estimateRepository;
    private final ChainRepository chainRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;

    public InvoiceGenerationService(
            EstimateRepository estimateRepository,
            ChainRepository chainRepository,
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository) {
        this.estimateRepository = estimateRepository;
        this.chainRepository = chainRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public Invoice generate(Long estimateId, InvoiceGenerationRequest request) {
        Estimate estimate = estimateRepository.findForUpdateByEstimateId(estimateId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estimate not found."));
        if (!estimate.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An invoice cannot be generated for an inactive estimate.");
        }
        if (invoiceRepository.findActiveByEstimateId(estimateId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An active invoice already exists for this estimate.");
        }

        BigDecimal amountPayable = amountPayable(estimate);
        List<Payment> receivedPayments =
                paymentRepository.findByEstimateIdAndStatusIgnoreCaseOrderByPaymentDateAsc(estimateId, "RECORDED");
        BigDecimal amountPaid = receivedPayments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (amountPaid.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Record a payment against this estimate before generating its invoice.");
        }
        if (amountPaid.compareTo(amountPayable) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Recorded payments exceed the estimate amount. Correct the payments before generating the invoice.");
        }

        Chain chain = chainRepository.findById(estimate.getChainId()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.CONFLICT, "The estimate's company no longer exists."));
        if (chain.getGstnNo() == null || chain.getGstnNo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The company's GSTIN is missing; update the chain before generating an invoice.");
        }

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber("INV-" + UUID.randomUUID().toString().toUpperCase());
        invoice.setEstimateId(estimateId);
        invoice.setClientId(estimate.getClientId());
        invoice.setChainId(chain.getChainId());
        invoice.setCompanyName(chain.getCompanyName());
        invoice.setGstnNo(chain.getGstnNo());
        invoice.setServiceDetails(estimate.getService());
        invoice.setQty(estimate.getQty());
        invoice.setCostPerQty(estimate.getCostPerUnit());
        invoice.setAmountPayable(amountPayable);
        invoice.setAmountPaid(amountPaid);
        invoice.setBalance(amountPayable.subtract(amountPaid));
        invoice.setDateOfPayment(receivedPayments.stream()
                .map(Payment::getPaymentDate)
                .filter(date -> date != null)
                .max(LocalDate::compareTo)
                .map(LocalDate::atStartOfDay)
                .orElse(null));
        invoice.setDateOfService(estimate.getDeliveryDate());
        invoice.setDeliveryDetails(estimate.getDeliveryDetails());
        invoice.setEmailId(request.emailId().trim());
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setDueDate(estimate.getDeliveryDate());
        invoice.setSubtotal(amountPayable);
        invoice.setGstAmount(BigDecimal.ZERO.setScale(2));
        invoice.setTotalAmount(amountPayable);
        invoice.setStatus(invoice.getBalance().signum() == 0 ? "PAID" : "PARTIAL");

        Invoice savedInvoice = invoiceRepository.saveAndFlush(invoice);
        for (Payment payment : receivedPayments) {
            payment.setInvoiceId(savedInvoice.getInvoiceId());
        }
        paymentRepository.saveAll(receivedPayments);
        return savedInvoice;
    }

    private BigDecimal amountPayable(Estimate estimate) {
        if (estimate.getTotalCost() != null) {
            return estimate.getTotalCost();
        }
        if (estimate.getTotalAmount() != null) {
            return estimate.getTotalAmount();
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT,
                "The estimate has no payable amount. Update the estimate before generating an invoice.");
    }
}
