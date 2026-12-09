package com.example.gestione_ordini.model.response;

import lombok.Data;

@Data
public class RigaOrdineResponse {
    Long prodottoId;
    String nome;
    int quantita;
    double prezzoUnitario;
    double totaleRiga;
}
