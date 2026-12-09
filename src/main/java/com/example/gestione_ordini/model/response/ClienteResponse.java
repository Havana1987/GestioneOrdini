package com.example.gestione_ordini.model.response;

import lombok.Data;

@Data
public class ClienteResponse {
    private Long id;
    private String nome;
    private String cognome;
    private String email;
    private String telefono;
    private String indirizzo;
    private String citta;
    private String cap;
}
