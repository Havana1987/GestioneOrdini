package com.example.gestione_ordini;

import com.example.gestione_ordini.controller.ClientiController;
import com.example.gestione_ordini.exceptions.ItemNotFoundException;
import com.example.gestione_ordini.service.ClienteService;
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

@WebMvcTest(ClientiController.class)
public class ClientiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClienteService clienteService;

    //CLIENTE INESISTENTE
    @Test
    void cercaCliente_404_cliente_non_trovato() throws Exception {

        when(clienteService.getClienteById(9L))
                .thenThrow(new ItemNotFoundException("Cliente 9 not found"));

        mockMvc.perform(get("/api/clienti/{id}", 9L))
                .andExpect((status().isNotFound()))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Elemento non trovato"));
    }
}
