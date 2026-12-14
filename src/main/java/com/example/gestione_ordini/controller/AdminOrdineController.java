package com.example.gestione_ordini.controller;

import com.example.gestione_ordini.model.enums.Stato;
import com.example.gestione_ordini.model.request.AggiornaStatoOrdineRequest;
import com.example.gestione_ordini.model.response.OrdineResponse;
import com.example.gestione_ordini.service.OrdineService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/ordini")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Ordini", description = "Operazioni amministrative sugli ordini")
public class AdminOrdineController {

    private final OrdineService service;

    public AdminOrdineController(OrdineService service) {
        this.service = service;
    }

    @GetMapping
    public List<OrdineResponse> getAllOrders(@RequestParam(required = false) Stato stato) {
        return service.getOrders(stato);
    }

    @GetMapping("/{id}")
    public OrdineResponse getOrdineById(@PathVariable("id") @Positive Long id) {
        return service.getOrdineById(id);
    }

    @PatchMapping("/{id}/stato")
    public OrdineResponse updateOrder(
            @PathVariable("id") @Positive Long id,
            @Valid @RequestBody AggiornaStatoOrdineRequest orderRequest) {
        return service.updateOrderStatus(id, orderRequest);
    }
}