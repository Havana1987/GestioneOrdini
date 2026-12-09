package com.example.gestione_ordini.controller;

import com.example.gestione_ordini.model.response.OrdineHistoryResponse;
import com.example.gestione_ordini.service.OrdineHistoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ordini")
public class OrdineHistoryController {

    private final OrdineHistoryService service;

    public OrdineHistoryController(OrdineHistoryService service) {this.service = service; }

    @GetMapping("/{id}/storico")
    public List<OrdineHistoryResponse> findByOrdineId(@Valid @PathVariable("id") @Positive Long ordineId) {
        return service.findByOrdineId(ordineId);
    }
}
