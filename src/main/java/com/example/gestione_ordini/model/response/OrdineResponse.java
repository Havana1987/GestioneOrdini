package com.example.gestione_ordini.model.response;

import com.example.gestione_ordini.model.enums.Stato;
import com.example.gestione_ordini.service.dto.ClientePerOrdineResponseDto;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@JsonPropertyOrder({
        "id",
        "codiceOrdine",
        "dataOrdine",
        "cliente",
        "prodotti",
        "totale",
        "stato"
})
public class OrdineResponse {
    private Long id;
    private String codiceOrdine;
    private LocalDateTime dataOrdine;
    private ClientePerOrdineResponseDto cliente;
    private List<RigaOrdineResponse> prodotti;
    private double totale;
    private Stato stato;
}
