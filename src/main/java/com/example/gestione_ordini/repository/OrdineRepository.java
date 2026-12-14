package com.example.gestione_ordini.repository;

import com.example.gestione_ordini.model.enums.Stato;
import com.example.gestione_ordini.repository.model.OrdineEntity;
import com.example.gestione_ordini.service.dto.StatisticheDTO;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrdineRepository extends JpaRepository<OrdineEntity, Long> {


    @EntityGraph(attributePaths = {"cliente", "righeOrdine", "righeOrdine.prodotto"})
    List<OrdineEntity> findByClienteEmailIgnoreCaseOrderByDataOrdineDesc(String email, Stato stato);

    List<OrdineEntity> findByStato(Stato stato);

    @Override
    @EntityGraph(attributePaths = {"cliente"})
    List<OrdineEntity> findAll();

    List<OrdineEntity> findByClienteId(Long clienteId);

    @Query("SELECT new com.example.gestione_ordini.service.dto.StatisticheDTO(str(o.stato), COUNT(o)) " +
            "FROM OrdineEntity o " +
            "GROUP BY o.stato")
    List<StatisticheDTO> countOrdiniPerStato();
}
