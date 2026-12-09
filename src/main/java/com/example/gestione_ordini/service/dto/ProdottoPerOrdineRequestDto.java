package com.example.gestione_ordini.service.dto;

import lombok.Data;

@Data
public class ProdottoPerOrdineRequestDto {
    Long prodottoId;
    int quantita;

    public ProdottoPerOrdineRequestDto() {}

    public ProdottoPerOrdineRequestDto(Long prodottoId, int quantita) {
        this.prodottoId = prodottoId;
        this.quantita = quantita;
    }
}
