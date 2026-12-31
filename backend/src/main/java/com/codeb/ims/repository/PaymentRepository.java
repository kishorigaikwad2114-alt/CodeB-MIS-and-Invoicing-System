package com.codeb.ims.repository;

import com.codeb.ims.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByEstimateIdAndStatusIgnoreCaseOrderByPaymentDateAsc(Long estimateId, String status);
    List<Payment> findByInvoiceIdAndStatusIgnoreCaseOrderByPaymentDateAsc(Long invoiceId, String status);

    @Query(value = "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE estimate_id = :estimateId AND UPPER(status) = 'RECORDED'",
            nativeQuery = true)
    BigDecimal sumRecordedByEstimateId(@Param("estimateId") Long estimateId);

    @Query(value = "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE invoice_id = :invoiceId AND UPPER(status) = 'RECORDED'",
            nativeQuery = true)
    BigDecimal sumRecordedByInvoiceId(@Param("invoiceId") Long invoiceId);
}
