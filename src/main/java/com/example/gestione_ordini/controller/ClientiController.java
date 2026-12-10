package com.example.gestione_ordini.controller;

import com.example.gestione_ordini.model.request.ClienteRequest;
import com.example.gestione_ordini.model.response.ClienteResponse;
import com.example.gestione_ordini.service.ClienteService;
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
@RequestMapping("/api/clienti")
@Tag(name = "Clienti", description = "Creazione e ricerca dei clienti")
public class ClientiController {

    private final ClienteService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un nuovo cliente", description = "Effettua validazione dei dati di input e " +
            "prende in input tutti i dati tranne id in quanto generato in automatico dall'applicazione.")
    @ApiResponse(responseCode = "201", description = "Cliente creato!")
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
                              "instance": "/api/clienti",
                              "timestamp": "2026-12-06T23:01:00Z",
                              "errors": {
                                "email": "L'indirizzo email non è nel formato corretto",
                                "cap": "Il CAP deve avere un valore numerico di 5 cifre"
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
                              "instance": "/api/clienti"
                            }
                            """
                            )
                    }
            )
    )
    @ApiResponse(responseCode = "417", description = "CAP inserito non valido",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ClienteResponse createCustomer(@Valid @RequestBody ClienteRequest customer) {
        return service.createCliente(customer);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Dettaglio di un cliente",
            description = "Viene estratto il cliente corrispondente all'id indicato.")
    @ApiResponse(responseCode = "200", description = "Cliente trovato")
    @ApiResponse(responseCode = "400", description = "id non valido",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Nessun cliente trovato con l'id fornito",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ClienteResponse getClienteById(@Valid @PathVariable("id") @Positive Long id) {
        return service.getClienteById(id);
    }

    @GetMapping
    @Operation(summary = "Lista dei clienti", description = "Può restituire: \n" +
            "1) Una lista vuota se non sono presenti risultati; \n" +
            "2) La lista di tutti i clienti.")
    @ApiResponse(responseCode = "200", description = "Lista dei clienti")
    public List<ClienteResponse> getAllCustomers() {
        return service.getCustomers();
    }
}
