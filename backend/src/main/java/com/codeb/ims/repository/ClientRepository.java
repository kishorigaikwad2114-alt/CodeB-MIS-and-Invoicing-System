package com.codeb.ims.repository;
import com.codeb.ims.model.Client;import org.springframework.data.jpa.repository.JpaRepository;
public interface ClientRepository extends JpaRepository<Client,Long>{long countByClientIdIsNotNull();}
