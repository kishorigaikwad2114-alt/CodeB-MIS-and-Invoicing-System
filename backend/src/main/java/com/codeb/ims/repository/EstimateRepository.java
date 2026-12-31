package com.codeb.ims.repository;
import com.codeb.ims.model.Estimate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface EstimateRepository extends JpaRepository<Estimate, Long> {
    @Query(value = "SELECT COUNT(*) FROM estimates WHERE is_active = TRUE", nativeQuery = true)
    long countActive();

    @Query(value = "SELECT COUNT(*) FROM estimates WHERE is_active = TRUE AND UPPER(status) = UPPER(:status)",
            nativeQuery = true)
    long countActiveByStatus(@Param("status") String status);

    List<Estimate> findAllByOrderByEstimateIdDesc();
}
