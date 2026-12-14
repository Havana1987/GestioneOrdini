package com.example.gestione_ordini.controller;

import com.example.gestione_ordini.model.enums.Stato;
import com.example.gestione_ordini.model.request.AggiornaStatoOrdineRequest;
import com.example.gestione_ordini.model.response.OrdineResponse;
import com.example.gestione_ordini.service.OrdineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ProblemDetail;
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
    @Operation(summary = "Lista degli ordini", description = "Può restituire: \n" +
            "1) Una lista vuota se non sono presenti risultati; \n" +
            "2) La lista di tutti gli ordini se il filtro 'stato' non è valorizzato; \n" +
            "3) La lista degli ordini aventi lo stato indicato nell'apposito filtro.")
    @ApiResponse(responseCode = "200", description = "Lista degli ordini")
    @ApiResponse(responseCode = "400", description = "Stato non ammesso",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public List<OrdineResponse> getAllOrders(@RequestParam(required = false) Stato stato) {
        return service.getOrders(stato);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Dettaglio di un ordine",
            description = "Viene estratto l'ordine corrispondente all'id indicato. \n" +
                    "L'admin può visualizzare gli ordini di tutti i clienti")
    public OrdineResponse getOrdineById(@PathVariable("id") @Positive Long id) {
        return service.getOrdineById(id);
    }

    @PatchMapping("/{id}/stato")
    @Operation(summary = "Effettua l'aggiornamento dello stato di un ordine", description = "Cambi di stato ammessi: RICEVUTO → IN_LAVORAZIONE/ANNULLATO; "
            + "IN_LAVORAZIONE → SPEDITO/ANNULLATO. SPEDITO e ANNULLATO sono stati finali.")
    @ApiResponse(responseCode = "200", description = "Stato aggiornato")
    @ApiResponse(responseCode = "400", description = "id non numerico, oppure stato mancante o inesistente",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ordine non trovato",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Transizione di stato non consentita",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public OrdineResponse updateOrder(
            @PathVariable("id") @Positive Long id,
            @Valid @RequestBody AggiornaStatoOrdineRequest orderRequest) {
        return service.updateOrderStatus(id, orderRequest);
    }
}