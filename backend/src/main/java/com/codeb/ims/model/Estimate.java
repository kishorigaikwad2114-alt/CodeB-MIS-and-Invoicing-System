package com.codeb.ims.model;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.LocalDate;
@Entity @Table(name="estimates")
public class Estimate {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long estimateId;
 @Column(nullable=false,unique=true) private String estimateNumber;
 @Column(nullable=false) private Long clientId; @Column(nullable=false) private Long chainId;
 private LocalDate estimateDate; private LocalDate validUntil; private String description;
 private BigDecimal subtotal=BigDecimal.ZERO;private BigDecimal taxAmount=BigDecimal.ZERO;private BigDecimal totalAmount=BigDecimal.ZERO;
 private String status="PENDING";
 public Long getEstimateId(){return estimateId;} public String getEstimateNumber(){return estimateNumber;} public void setEstimateNumber(String v){estimateNumber=v;}
 public Long getClientId(){return clientId;} public void setClientId(Long v){clientId=v;} public Long getChainId(){return chainId;} public void setChainId(Long v){chainId=v;}
 public LocalDate getEstimateDate(){return estimateDate;} public void setEstimateDate(LocalDate v){estimateDate=v;} public LocalDate getValidUntil(){return validUntil;} public void setValidUntil(LocalDate v){validUntil=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;} public BigDecimal getSubtotal(){return subtotal;} public void setSubtotal(BigDecimal v){subtotal=v;}
 public BigDecimal getTaxAmount(){return taxAmount;} public void setTaxAmount(BigDecimal v){taxAmount=v;} public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal v){totalAmount=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
