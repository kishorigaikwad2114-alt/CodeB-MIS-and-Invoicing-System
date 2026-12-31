package com.codeb.ims.repository;

import com.codeb.ims.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    long countByStatusIgnoreCase(String status);

    @Query(value = "SELECT * FROM invoices WHERE estimate_id = :estimateId AND is_active = TRUE LIMIT 1",
            nativeQuery = true)
    Optional<Invoice> findActiveByEstimateId(@Param("estimateId") Long estimateId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Invoice i WHERE i.invoiceId = :invoiceId")
    Optional<Invoice> findForUpdateByInvoiceId(@Param("invoiceId") Long invoiceId);

    List<Invoice> findAllByOrderByInvoiceIdDesc();

    @Query(value = "SELECT COUNT(*) FROM invoices WHERE is_active = TRUE", nativeQuery = true)
    long countActive();
}
