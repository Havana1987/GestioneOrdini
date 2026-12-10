package com.example.gestione_ordini.controller;


import com.example.gestione_ordini.client.AddressClient;
import com.example.gestione_ordini.model.response.AddressResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/indirizzi/verifica")
public class VerificaIndirizziController {

    private final AddressClient addressClient;

    public VerificaIndirizziController(AddressClient addressClient) {
        this.addressClient = addressClient;
    }

    @GetMapping
    public AddressResponse verificaCap(@Valid @RequestParam String cap) {
        return addressClient.verificaCap(cap);
    }
}
