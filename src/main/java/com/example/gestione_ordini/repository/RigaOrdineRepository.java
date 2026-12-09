package com.example.gestione_ordini.repository;

import com.example.gestione_ordini.repository.model.RigaOrdineEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RigaOrdineRepository extends JpaRepository<RigaOrdineEntity, Long> {

    @EntityGraph(attributePaths = {"prodotto"})
    List<RigaOrdineEntity> findByOrdineId(Long ordineId);

    @EntityGraph(attributePaths = {"ordine", "ordine.cliente"})
    List<RigaOrdineEntity> findByProdottoId(Long prodottoId);
}