package com.example.gestione_ordini.controller;


import com.example.gestione_ordini.client.AddressClient;
import com.example.gestione_ordini.model.response.AddressResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/indirizzi/verifica")
@Tag(name = "Verifica indirizzi", description = "Verifica l'indirizzo di un cliente")
public class VerificaIndirizziController {

    private final AddressClient addressClient;

    public VerificaIndirizziController(AddressClient addressClient) {
        this.addressClient = addressClient;
    }

    @GetMapping
    @Operation(summary = "Verifica CAP",
            description = "Viene la validità del cap inserito.")
    @ApiResponse(responseCode = "200", description = "CAP valido / CAP non valido")
    @ApiResponse(responseCode = "500", description = "Errore generico",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "504", description = "Errore timeout",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public AddressResponse verificaCap(@Valid @RequestParam String cap) {
        return addressClient.verificaCap(cap);
    }
}
