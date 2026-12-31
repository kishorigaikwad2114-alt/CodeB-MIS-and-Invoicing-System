package com.codeb.ims.model;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.LocalDate;
@Entity @Table(name="payments")
public class Payment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long paymentId;private Long invoiceId;
 private BigDecimal amount;private LocalDate paymentDate;private String paymentMethod;private String referenceNumber;private String status="RECORDED";
 public Long getPaymentId(){return paymentId;} public Long getInvoiceId(){return invoiceId;} public void setInvoiceId(Long v){invoiceId=v;}
 public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;} public LocalDate getPaymentDate(){return paymentDate;} public void setPaymentDate(LocalDate v){paymentDate=v;}
 public String getPaymentMethod(){return paymentMethod;} public void setPaymentMethod(String v){paymentMethod=v;} public String getReferenceNumber(){return referenceNumber;} public void setReferenceNumber(String v){referenceNumber=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
