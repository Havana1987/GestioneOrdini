package com.example.gestione_ordini.model.response;

import lombok.Data;

@Data
public class ProdottoResponse {
    private Long id;
    private String codice;
    private String nome;
    private String descrizione;
    private double prezzo;
    private boolean disponibile;
}
