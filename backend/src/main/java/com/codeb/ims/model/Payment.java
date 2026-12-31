package com.codeb.ims.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    private Long invoiceId;
    private Long estimateId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate paymentDate;

    private String paymentMethod;
    private String referenceNumber;
    private String status = "RECORDED";

    public Long getPaymentId() { return paymentId; }
    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long value) { invoiceId = value; }
    public Long getEstimateId() { return estimateId; }
    public void setEstimateId(Long value) { estimateId = value; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal value) { amount = value; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate value) { paymentDate = value; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String value) { paymentMethod = value; }
    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String value) { referenceNumber = value; }
    public String getStatus() { return status; }
    public void setStatus(String value) { status = value; }
}
