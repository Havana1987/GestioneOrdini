package com.example.gestione_ordini.controller;

import com.example.gestione_ordini.model.request.ProdottoRequest;
import com.example.gestione_ordini.model.response.ProdottoResponse;
import com.example.gestione_ordini.service.ProdottoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/api/prodotti")
@Tag(name = "Prodotti", description = "Creazione e ricerca dei prodotti")
public class ProdottiController {

    private final ProdottoService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un nuovo prodotto", description = "Effettua validazione dei dati di input e " +
            "prende in input tutti i dati tranne id in quanto generato in automatico dall'applicazione.")
    @ApiResponse(responseCode = "201", description = "Prodotto creato!")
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
                              "instance": "/api/prodotti",
                              "timestamp": "2026-12-06T23:01:00Z",
                              "errors": {
                                "prezzo": "Il prezzo deve essere numerico con due decimali",
                                "disponibile": "Questo parametro può assumere solo valori true/false"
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
                              "instance": "/api/prodotti"
                            }
                            """
                            )
                    }
            )
    )
    public ProdottoResponse createProduct(@Valid @RequestBody ProdottoRequest product) {
        return service.createProdotto(product);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Dettaglio di un prodotto",
            description = "Viene estratto il prodotto corrispondente all'id indicato.")
    @ApiResponse(responseCode = "200", description = "Prodotto trovato")
    @ApiResponse(responseCode = "400", description = "id non valido",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Nessun prodotto trovato con l'id fornito",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ProdottoResponse getProdottoById(@Valid @PathVariable("id") @Positive Long id) {
        return service.getProdottoById(id);
    }

    @GetMapping
    @Operation(summary = "Lista dei prodotti disponibili", description = "Può restituire: \n" +
            "1) Una lista vuota se non sono presenti risultati; \n" +
            "2) La lista di tutti i prodotti disponibili.")
    @ApiResponse(responseCode = "200", description = "Lista dei prodotti disponibili")
    public List<ProdottoResponse> getAllCustomers() {
        return service.getAvailableProducts();
    }
}
