package com.codeb.ims.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long invoiceId;

    @Column(nullable = false, unique = true, length = 40)
    private String invoiceNumber;

    private Long estimateId;
    private Long clientId;

    @Column(nullable = false)
    private Long chainId;

    @Column(length = 255)
    private String companyName;

    @Column(length = 15)
    private String gstnNo;

    @Column(length = 100)
    private String serviceDetails;

    private Integer qty;

    @Column(precision = 12, scale = 2)
    private BigDecimal costPerQty;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amountPayable;

    @Column(precision = 12, scale = 2)
    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal balance;

    private LocalDateTime dateOfPayment;
    private LocalDate dateOfService;

    @Column(length = 100)
    private String deliveryDetails;

    @Column(length = 50)
    private String emailId;

    private LocalDate invoiceDate;
    private LocalDate dueDate;

    @Column(precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(precision = 12, scale = 2)
    private BigDecimal gstAmount;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalAmount;

    private String status = "UNPAID";

    @Column(name = "is_active", nullable = false,
            columnDefinition = "BOOLEAN NOT NULL DEFAULT TRUE")
    private boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false,
            columnDefinition = "DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false,
            columnDefinition = "DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getInvoiceId() { return invoiceId; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String value) { invoiceNumber = value; }
    public Long getEstimateId() { return estimateId; }
    public void setEstimateId(Long value) { estimateId = value; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long value) { clientId = value; }
    public Long getChainId() { return chainId; }
    public void setChainId(Long value) { chainId = value; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String value) { companyName = value; }
    public String getGstnNo() { return gstnNo; }
    public void setGstnNo(String value) { gstnNo = value; }
    public String getServiceDetails() { return serviceDetails; }
    public void setServiceDetails(String value) { serviceDetails = value; }
    public Integer getQty() { return qty; }
    public void setQty(Integer value) { qty = value; }
    public BigDecimal getCostPerQty() { return costPerQty; }
    public void setCostPerQty(BigDecimal value) { costPerQty = value; }
    public BigDecimal getAmountPayable() { return amountPayable; }
    public void setAmountPayable(BigDecimal value) { amountPayable = value; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal value) { amountPaid = value; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal value) { balance = value; }
    public LocalDateTime getDateOfPayment() { return dateOfPayment; }
    public void setDateOfPayment(LocalDateTime value) { dateOfPayment = value; }
    public LocalDate getDateOfService() { return dateOfService; }
    public void setDateOfService(LocalDate value) { dateOfService = value; }
    public String getDeliveryDetails() { return deliveryDetails; }
    public void setDeliveryDetails(String value) { deliveryDetails = value; }
    public String getEmailId() { return emailId; }
    public void setEmailId(String value) { emailId = value; }
    public LocalDate getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(LocalDate value) { invoiceDate = value; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate value) { dueDate = value; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal value) { subtotal = value; }
    public BigDecimal getGstAmount() { return gstAmount; }
    public void setGstAmount(BigDecimal value) { gstAmount = value; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal value) { totalAmount = value; }
    public String getStatus() { return status; }
    public void setStatus(String value) { status = value; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean value) { isActive = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
