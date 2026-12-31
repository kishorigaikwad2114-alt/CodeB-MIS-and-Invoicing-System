package com.codeb.ims.repository;
import com.codeb.ims.model.Estimate;import org.springframework.data.jpa.repository.JpaRepository;
public interface EstimateRepository extends JpaRepository<Estimate,Long>{long countByStatusIgnoreCase(String status);}
