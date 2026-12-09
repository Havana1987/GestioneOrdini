package com.example.gestione_ordini.service;

import com.example.gestione_ordini.mapper.OrdineHistoryMapper;
import com.example.gestione_ordini.model.request.OrdineHistoryRequest;
import com.example.gestione_ordini.model.response.OrdineHistoryResponse;
import com.example.gestione_ordini.repository.OrdineHistoryRepository;
import com.example.gestione_ordini.repository.model.OrdineHistory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrdineHistoryService {

    private final OrdineHistoryRepository repository;
    private final OrdineHistoryMapper mapper;

    public OrdineHistoryService(OrdineHistoryRepository repository, OrdineHistoryMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public OrdineHistoryResponse create(OrdineHistoryRequest request) {
        OrdineHistory ordineHistory = mapper.toOrdineHistory(request);

        OrdineHistory saved = repository.save(ordineHistory);

        return mapper.toResponse(saved);
    }

    public List<OrdineHistoryResponse> findByOrdineId(Long ordineId) {
        return repository.findByOrdineId(ordineId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

}
