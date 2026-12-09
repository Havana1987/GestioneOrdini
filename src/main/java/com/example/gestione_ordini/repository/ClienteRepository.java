package com.example.gestione_ordini.repository;

import com.example.gestione_ordini.repository.model.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<ClienteEntity, Long> {
}
