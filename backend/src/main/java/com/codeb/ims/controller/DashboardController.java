package com.codeb.ims.controller;
import com.codeb.ims.repository.*;import org.springframework.web.bind.annotation.*;import java.util.Map;
@RestController @RequestMapping("/api/dashboard")
public class DashboardController {
 private final ClientRepository clients;private final EstimateRepository estimates;private final InvoiceRepository invoices;
 public DashboardController(ClientRepository c,EstimateRepository e,InvoiceRepository i){clients=c;estimates=e;invoices=i;}
 @GetMapping("/summary") public Map<String,Long> summary(){return Map.of("totalClients",clients.count(),"totalEstimates",estimates.countActive(),"pendingEstimates",estimates.countActiveByStatus("PENDING"),"totalInvoices",invoices.count(),"paidInvoices",invoices.countByStatusIgnoreCase("PAID"),"pendingInvoices",invoices.countByStatusIgnoreCase("UNPAID"));}
}
