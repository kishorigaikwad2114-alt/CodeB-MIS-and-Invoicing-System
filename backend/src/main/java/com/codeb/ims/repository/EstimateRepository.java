package com.codeb.ims.repository;
import com.codeb.ims.model.Estimate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
public interface EstimateRepository extends JpaRepository<Estimate, Long> {
    @Query(value = "SELECT COUNT(*) FROM estimates WHERE is_active = TRUE", nativeQuery = true)
    long countActive();

    @Query(value = "SELECT COUNT(*) FROM estimates WHERE is_active = TRUE AND UPPER(status) = UPPER(:status)",
            nativeQuery = true)
    long countActiveByStatus(@Param("status") String status);

    List<Estimate> findAllByOrderByEstimateIdDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Estimate e WHERE e.estimateId = :estimateId")
    Optional<Estimate> findForUpdateByEstimateId(@Param("estimateId") Long estimateId);
}
