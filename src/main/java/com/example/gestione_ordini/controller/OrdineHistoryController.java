package com.example.gestione_ordini.controller;

import com.example.gestione_ordini.model.response.OrdineHistoryResponse;
import com.example.gestione_ordini.service.OrdineHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ordini")
@Tag(name = "Storico Ordini", description = "Ricerca dello storico di uno specifico ordine")
public class OrdineHistoryController {

    private final OrdineHistoryService service;

    public OrdineHistoryController(OrdineHistoryService service) {this.service = service; }

    @GetMapping("/{id}/storico")
    @PreAuthorize("@orderSecurity.canAccessOrder(#ordineId, authentication)")
    @Operation(summary = "Storico di un ordine",
            description = "Viene mostrato lo storico dell'ordine corrispondente all'id indicato.")
    @ApiResponse(responseCode = "200", description = "Storico ordine")
    @ApiResponse(responseCode = "400", description = "id non valido",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public List<OrdineHistoryResponse> findByOrdineId(@Valid @PathVariable("id") @Positive Long ordineId) {
        return service.findByOrdineId(ordineId);
    }
}
