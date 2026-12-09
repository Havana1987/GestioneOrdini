package com.example.gestione_ordini.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProdottoRequest {
    @NotBlank
    @Schema(description = "Codice prodotto", example = "PROD-001")
    private String codice;

    @NotBlank
    @Schema(description = "Nome prodotto", example = "Iphone 16")
    private String nome;

    @Schema(description = "Descrizione prodotto", example = "Iphone 16 Pro 512GB Titanio")
    private String descrizione;

    @NotNull
    @Positive
    @Schema(description = "Prezzo prodotto", example = "558.00")
    private double prezzo;

    @NotNull
    @Schema(description = "Prodotto disponibile (true/false)", example = "true")
    private boolean disponibile;
}
