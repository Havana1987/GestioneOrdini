package com.example.gestione_ordini.repository;

import com.example.gestione_ordini.repository.model.OrdineHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface OrdineHistoryRepository extends MongoRepository<OrdineHistory, String> {
    List<OrdineHistory> findByOrdineId(Long id);
}
