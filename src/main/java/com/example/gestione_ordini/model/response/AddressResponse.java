package com.example.gestione_ordini.model.response;

import lombok.Data;

@Data
public class AddressResponse {
    String cap;
    String comune;
    boolean valido;
}
