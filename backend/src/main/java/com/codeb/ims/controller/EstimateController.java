package com.codeb.ims.controller;
import com.codeb.ims.model.Estimate;import com.codeb.ims.repository.EstimateRepository;
import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/estimates")
public class EstimateController {
 private final EstimateRepository repo;public EstimateController(EstimateRepository r){repo=r;}
 @GetMapping public List<Estimate> all(){return repo.findAll();}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Estimate create(@RequestBody Estimate e){if(e.getSubtotal()!=null&&e.getTaxAmount()!=null)e.setTotalAmount(e.getSubtotal().add(e.getTaxAmount()));return repo.save(e);}
 @PutMapping("/{id}") public Estimate update(@PathVariable Long id,@RequestBody Estimate e){Estimate x=repo.findById(id).orElseThrow();x.setStatus(e.getStatus());x.setDescription(e.getDescription());x.setValidUntil(e.getValidUntil());return repo.save(x);}
}
