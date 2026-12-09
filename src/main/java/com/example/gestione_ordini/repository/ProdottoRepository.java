package com.example.gestione_ordini.repository;

import com.example.gestione_ordini.repository.model.ProdottoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProdottoRepository extends JpaRepository<ProdottoEntity, Long> {

    @Query("SELECT p FROM ProdottoEntity p WHERE p.disponibile = true")
    List<ProdottoEntity> findAvailableProducts();
}
