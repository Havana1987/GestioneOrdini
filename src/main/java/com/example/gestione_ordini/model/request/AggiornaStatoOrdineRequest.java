package com.example.gestione_ordini.model.request;

import com.example.gestione_ordini.model.enums.Stato;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AggiornaStatoOrdineRequest {
    @NotNull
    private Stato stato;
}
