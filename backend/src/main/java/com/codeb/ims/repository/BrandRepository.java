package com.codeb.ims.repository;

import com.codeb.ims.model.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BrandRepository extends JpaRepository<Brand, Long> {
    List<Brand> findAllByOrderByBrandIdAsc();

    @Query(value = "SELECT COUNT(*) FROM subzones WHERE brand_id = :brandId", nativeQuery = true)
    long countSubzonesByBrandId(@Param("brandId") Long brandId);
}
