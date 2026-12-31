package com.codeb.ims.repository;

import com.codeb.ims.model.Chain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChainRepository extends JpaRepository<Chain, Long> {
    List<Chain> findAllByOrderByChainIdAsc();

    boolean existsByGstnNoIgnoreCase(String gstnNo);

    boolean existsByGstnNoIgnoreCaseAndChainIdNot(String gstnNo, Long chainId);

    @Query(value = "SELECT COUNT(*) FROM brands WHERE chain_id = :chainId", nativeQuery = true)
    long countBrandsByChainId(@Param("chainId") Long chainId);
}
