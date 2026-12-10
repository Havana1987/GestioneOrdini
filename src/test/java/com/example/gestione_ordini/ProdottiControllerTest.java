package com.example.gestione_ordini;

import com.example.gestione_ordini.controller.ProdottiController;
import com.example.gestione_ordini.exceptions.ItemNotFoundException;
import com.example.gestione_ordini.service.ProdottoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProdottiController.class)
public class ProdottiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdottoService prodottoService;

    //PRODOTTO INESISTENTE
    @Test
    void cercaProdotto_404_prodotto_non_trovato() throws Exception {

        when(prodottoService.getProdottoById(9L))
                .thenThrow(new ItemNotFoundException("Prodotto 9 not Found"));

        mockMvc.perform(get("/api/prodotti/{id}", 9L))
                .andExpect((status().isNotFound()))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Elemento non trovato"));
    }
}
