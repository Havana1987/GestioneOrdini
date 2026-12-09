package com.example.gestione_ordini.model.request;

import com.example.gestione_ordini.model.enums.Operazione;
import com.example.gestione_ordini.model.enums.Stato;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record OrdineHistoryRequest(
        @NotNull
        Long ordineId,

        @NotBlank
        String codiceOrdine,

        @NotBlank
        String username,

        @NotBlank
        Operazione operazione,

        Stato statoPrecedente,

        Stato statoNuovo,

        @NotBlank
        String descrizione,

        @NotNull
        LocalDateTime timestamp
) {
}
