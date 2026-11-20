package com.example.gestione_ordini.model.response;

import com.example.gestione_ordini.model.enums.Stato;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrdineResponse {
    private Long id;
    private String codiceOrdine;
    private LocalDateTime dataOrdine;
    private String nomeCliente;
    private String cognomeCliente;
    private String emailCliente;
    private String telefonoCliente;
    private String indirizzoSpedizione;
    private String cittaSpedizione;
    private String cap;
    private String prodotto;
    private Integer quantita;
    private double prezzoUnitario;
    private double totale;
    private Stato stato;
}
