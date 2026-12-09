package com.example.gestione_ordini.model.request;

import com.example.gestione_ordini.service.dto.ProdottoPerOrdineRequestDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class OrdineRequest {

    @NotNull
    @Positive
    @Schema(description = "Identificativo del cliente per il quale creare l'ordine", example = "1L")
    private Long clienteId;

    @NotNull
    @Schema(description = "Elenco dei prodotti da inserire nell'ordine e rispettive quantita", example = "\"prodotti\" : [" +
            "{\"prodottoId\": 1, \"quantita\": 2}," +
            "{\"prodottoId\": 2, \"quantita\": 1}" +
            "]")
    private List<ProdottoPerOrdineRequestDto> prodotti;
}
