package com.codeb.ims.repository;
import com.codeb.ims.model.Invoice;import org.springframework.data.jpa.repository.JpaRepository;
public interface InvoiceRepository extends JpaRepository<Invoice,Long>{long countByStatusIgnoreCase(String status);}
