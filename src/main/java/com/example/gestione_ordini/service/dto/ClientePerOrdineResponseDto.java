package com.example.gestione_ordini.service.dto;

import lombok.Data;

@Data
public class ClientePerOrdineResponseDto {
    Long id;
    String nome;
    String cognome;

    public ClientePerOrdineResponseDto() {}

    public ClientePerOrdineResponseDto(Long id, String nome, String cognome) {
        this.id = id;
        this.nome = nome;
        this.cognome = cognome;
    }

}
