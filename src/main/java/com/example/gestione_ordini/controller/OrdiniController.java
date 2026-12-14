package com.example.gestione_ordini.controller;

import com.example.gestione_ordini.model.enums.Stato;
import com.example.gestione_ordini.model.request.AggiornaStatoOrdineRequest;
import com.example.gestione_ordini.model.request.OrdineRequest;
import com.example.gestione_ordini.model.response.OrdineResponse;
import com.example.gestione_ordini.service.OrdineService;
import com.example.gestione_ordini.service.dto.StatisticheDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/api")
@Tag(name = "Ordini", description = "Creazione, ricerca e aggiornamento dello stato degli ordini")
public class OrdiniController {

    private final OrdineService service;

    @PostMapping("/ordini")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Crea un nuovo ordine", description = "Effettua validazione dei dati di input e " +
            "prende in input tutti i dati tranne id, codiceOrdine, dataOrdine, " +
            "totale e stato in quanto generati in automatico dall'applicazione.")
    @ApiResponse(responseCode = "201", description = "Ordine creato!")
    @ApiResponse(
            responseCode = "400",
            description = "Dati della richiesta non validi o JSON malformato",
            content = @Content(
                    mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class),
                    examples = {
                            @ExampleObject(
                                    name = "ErroreValidazione",
                                    summary = "Errore di validazione campi",
                                    value = """
                            {
                              "type": "about.blank",
                              "title": "Errore di validazione",
                              "status": 400,
                              "detail": "I dati inviati non hanno superato la validazione.",
                              "instance": "/api/ordini",
                              "timestamp": "2026-11-19T23:40:00Z",
                              "errors": {
                                "clienteId": "L'identificativo del cliente deve avere un valore numerico"
                              }
                            }
                            """
                            ),
                            @ExampleObject(
                                    name = "JsonMalformato",
                                    summary = "Sintassi JSON errata",
                                    value = """
                            {
                              "type": "about.blank",
                              "title": "JSON non leggibile",
                              "status": 400,
                              "detail": "Il corpo della richiesta contiene sintassi JSON non valida.",
                              "instance": "/api/ordini"
                            }
                            """
                            )
                    }
            )
    )
    public OrdineResponse createOrder(@Valid @RequestBody OrdineRequest order) throws AccessDeniedException {
        return service.createOrdine(order);
    }

    @GetMapping("/ordini/{id}")
    @PreAuthorize("@orderSecurity.canAccessOrder(#id, authentication)")
    @Operation(summary = "Dettaglio di un ordine",
            description = "Viene estratto l'ordine corrispondente all'id indicato.")
    @ApiResponse(responseCode = "200", description = "Ordine trovato")
    @ApiResponse(responseCode = "400", description = "id non valido",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Nessun ordine trovato con l'id fornito",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public OrdineResponse getOrdineById(@Valid @PathVariable("id") @Positive Long id) {
        return service.getOrdineById(id);
    }

    @GetMapping("/ordini")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lista degli ordini", description = "Può restituire: \n" +
            "1) Una lista vuota se non sono presenti risultati; \n" +
            "2) La lista di tutti gli ordini se il filtro 'stato' non è valorizzato; \n" +
            "3) La lista degli ordini aventi lo stato indicato nell'apposito filtro.")
    @ApiResponse(responseCode = "200", description = "Lista degli ordini")
    @ApiResponse(responseCode = "400", description = "Stato non ammesso",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public List<OrdineResponse> getAllOrders(
            @Valid @RequestParam(required = false) Stato stato
    ) {
        return service.getOrders(stato);
    }

    @PatchMapping("/ordini/{id}/stato")
    @PreAuthorize("hasRole('ADMIN')")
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

    @GetMapping("/ordini/statistiche/stato")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Numero di ordini per stato", description = "Conta gli ordini classificandoli per stato.")
    @ApiResponse(responseCode = "200", description = "Lista di oggetti {stato, conteggio}")
    public List<StatisticheDTO> getStatistichePerStato(){
        return service.statistiche();
    }

    @GetMapping("/ordini/clienti/{clienteId}")
    @PreAuthorize("@orderSecurity.canAccessCliente(#clienteId, authentication)")
    @Operation(summary = "Ordini di un cliente",
            description = "Lista degli ordini effettuati dal cliente corrispondente all'id indicato.")
    public List<OrdineResponse> getListaOrdiniCliente(@PathVariable("clienteId") @Positive Long clienteId) {
        return service.getOrdiniByClienteId(clienteId);
    }

    @GetMapping("/user/ordini")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<OrdineResponse> getMieiOrdini(Authentication authentication, @Valid @RequestParam(required = false) Stato stato) {
        String username = authentication.getName();
        return service.findOrdiniByUsername(username, stato);
    }


}
