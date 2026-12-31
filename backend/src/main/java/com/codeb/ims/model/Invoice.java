package com.codeb.ims.model;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.LocalDate;
@Entity @Table(name="invoices")
public class Invoice {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long invoiceId;
 @Column(nullable=false,unique=true) private String invoiceNumber;private Long estimateId;private Long clientId;private Long chainId;
 private LocalDate invoiceDate;private LocalDate dueDate;private BigDecimal subtotal;private BigDecimal gstAmount;private BigDecimal totalAmount;
 private String status="UNPAID";
 public Long getInvoiceId(){return invoiceId;} public String getInvoiceNumber(){return invoiceNumber;} public void setInvoiceNumber(String v){invoiceNumber=v;}
 public Long getEstimateId(){return estimateId;} public void setEstimateId(Long v){estimateId=v;} public Long getClientId(){return clientId;} public void setClientId(Long v){clientId=v;}
 public Long getChainId(){return chainId;} public void setChainId(Long v){chainId=v;} public LocalDate getInvoiceDate(){return invoiceDate;} public void setInvoiceDate(LocalDate v){invoiceDate=v;}
 public LocalDate getDueDate(){return dueDate;} public void setDueDate(LocalDate v){dueDate=v;} public BigDecimal getSubtotal(){return subtotal;} public void setSubtotal(BigDecimal v){subtotal=v;}
 public BigDecimal getGstAmount(){return gstAmount;} public void setGstAmount(BigDecimal v){gstAmount=v;} public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal v){totalAmount=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
