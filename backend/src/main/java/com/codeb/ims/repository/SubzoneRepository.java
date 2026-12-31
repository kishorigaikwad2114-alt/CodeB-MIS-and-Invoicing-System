package com.codeb.ims.repository;

import com.codeb.ims.model.Subzone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubzoneRepository extends JpaRepository<Subzone, Long> {
    List<Subzone> findAllByOrderBySubzoneIdAsc();
}
