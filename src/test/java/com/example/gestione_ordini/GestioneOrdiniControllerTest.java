package com.example.gestione_ordini;

import com.example.gestione_ordini.controller.GestioneOrdiniController;
import com.example.gestione_ordini.model.enums.Stato;
import com.example.gestione_ordini.model.request.AggiornaStatoOrdineRequest;
import com.example.gestione_ordini.model.request.OrdineRequest;
import com.example.gestione_ordini.model.response.OrdineResponse;
import com.example.gestione_ordini.service.OrdineService;
import com.example.gestione_ordini.service.dto.StatisticheDTO;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GestioneOrdiniController.class)
public class GestioneOrdiniControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private OrdineService ordineService;

    @Test
    void creaOrdine_datiValidi_201() throws Exception {
        OrdineRequest ordineRequest = new OrdineRequest();
        setDatiOrdineRequest(ordineRequest);

        OrdineResponse ordineSalvato = new OrdineResponse();
        setDatiOrdineResponse(ordineSalvato, 1L, "fhddfjhfdjkshfjksdhkhkfdshk", LocalDateTime.now(), 0, Stato.RICEVUTO, "Stefano");

        when(ordineService.createOrdine(any(OrdineRequest.class))).thenReturn(ordineSalvato);

        mockMvc.perform(post("/api/ordini")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(ordineRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nomeCliente").value("Stefano"));
    }

    @Test
    void getListaOrdiniFiltratiPerStato() throws Exception {
        OrdineResponse ordine1 = new OrdineResponse();
        setDatiOrdineResponse(ordine1, 1L, "fhddfjhfdjkshfjksdhkhkfdshk", LocalDateTime.now(), 0, Stato.RICEVUTO, "Stefano");
        OrdineResponse ordine2 = new OrdineResponse();
        setDatiOrdineResponse(ordine2, 2L, "ghjshsdhjkfsdjkhfjkdshfjksd", LocalDateTime.now(), 0, Stato.IN_LAVORAZIONE, "Giulio");
        List<OrdineResponse> listaOrdini = new ArrayList<>();
        listaOrdini.add(ordine1);

        when(ordineService.getOrders(any())).thenReturn(listaOrdini);

        mockMvc.perform(get("/api/ordini?stato=RICEVUTO"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].nomeCliente").value("Stefano"));
    }

    @Test
    void getListaOrdiniNonFiltratiPerStato() throws Exception {
        OrdineResponse ordine1 = new OrdineResponse();
        setDatiOrdineResponse(ordine1, 1L, "fhddfjhfdjkshfjksdhkhkfdshk", LocalDateTime.now(), 0, Stato.RICEVUTO, "Stefano");
        OrdineResponse ordine2 = new OrdineResponse();
        setDatiOrdineResponse(ordine2, 2L, "ghjshsdhjkfsdjkhfjkdshfjksd", LocalDateTime.now(), 0, Stato.IN_LAVORAZIONE, "Giulio");
        List<OrdineResponse> listaOrdini = new ArrayList<>();
        listaOrdini.add(ordine1);
        listaOrdini.add(ordine2);

        when(ordineService.getOrders(any())).thenReturn(listaOrdini);

        mockMvc.perform(get("/api/ordini"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].nomeCliente").value("Stefano"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].nomeCliente").value("Giulio"));
    }

    @Test
    void aggiornaStato_200() throws Exception {
        AggiornaStatoOrdineRequest aggiornaStatoOrdineRequest = new AggiornaStatoOrdineRequest();
        aggiornaStatoOrdineRequest.setStato(Stato.IN_LAVORAZIONE);

        OrdineResponse ordine1 = new OrdineResponse();
        setDatiOrdineResponse(ordine1, 1L, "fhddfjhfdjkshfjksdhkhkfdshk", LocalDateTime.now(), 0, Stato.RICEVUTO, "Stefano");

        aggiornaStatoOrdineResponse(ordine1, aggiornaStatoOrdineRequest.getStato());

        when(ordineService.updateOrderStatus(anyLong(), any(AggiornaStatoOrdineRequest.class))).thenReturn(ordine1);

        mockMvc.perform(patch("/api/ordini/{id}/stato", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(aggiornaStatoOrdineRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nomeCliente").value("Stefano"))
                .andExpect(jsonPath("$.stato").value("IN_LAVORAZIONE"));
    }

    @Test
    void getOrdine_200() throws Exception {
        OrdineResponse ordineEstratto = new OrdineResponse();
        setDatiOrdineResponse(ordineEstratto, 1L, "fhddfjhfdjkshfjksdhkhkfdshk", LocalDateTime.now(), 0, Stato.RICEVUTO, "Stefano");

        when(ordineService.getOrdineById(anyLong())).thenReturn(ordineEstratto);

        mockMvc.perform(get("/api/ordini/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nomeCliente").value("Stefano"));
    }

    @Test
    void getStatistiche_200() throws Exception {
        StatisticheDTO statRicevuto = new StatisticheDTO();
        statRicevuto.setStato(Stato.RICEVUTO.name());
        statRicevuto.setConteggio(2L);

        StatisticheDTO statInLavorazione = new StatisticheDTO();
        statInLavorazione.setStato(Stato.IN_LAVORAZIONE.name());
        statInLavorazione.setConteggio(2L);

        List<StatisticheDTO> listaStatistiche = new ArrayList<>();
        listaStatistiche.add(statRicevuto);
        listaStatistiche.add(statInLavorazione);

        when(ordineService.statistiche()).thenReturn(listaStatistiche);

        mockMvc.perform(get("/api/ordini/statistiche/stato", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].conteggio").value(2L))
                .andExpect(jsonPath("$[0].stato").value("RICEVUTO"))
                .andExpect(jsonPath("$[1].conteggio").value(2L))
                .andExpect(jsonPath("$[1].stato").value("IN_LAVORAZIONE"));
    }

    private void setDatiOrdineRequest(OrdineRequest request) {
        request.setNomeCliente("Stefano");
        request.setCognomeCliente("Bianchi");
        request.setEmailCliente("stefano.bianchi@abc.com");
        request.setTelefonoCliente("02 80274568");
        request.setIndirizzoSpedizione("Via Dei Tigli, 15");
        request.setCittaSpedizione("Milano");
        request.setCap("20100");
        request.setProdotto("Iphone 16");
        request.setQuantita(2);
        request.setPrezzoUnitario(558);
    }

    private void setDatiOrdineResponse(OrdineResponse response, Long id, String codiceOrdine, LocalDateTime dataOrdine, double totale, Stato stato, String nomeCliente) {
        response.setId(id);
        response.setNomeCliente(nomeCliente);
        response.setCognomeCliente("Bianchi");
        response.setEmailCliente("stefano.bianchi@abc.com");
        response.setTelefonoCliente("02 80274568");
        response.setIndirizzoSpedizione("Via Dei Tigli, 15");
        response.setCittaSpedizione("Milano");
        response.setCap("20100");
        response.setProdotto("Iphone 16");
        response.setQuantita(2);
        response.setPrezzoUnitario(558);
        response.setCodiceOrdine(codiceOrdine);
        response.setDataOrdine(dataOrdine);
        response.setTotale(totale);
        response.setStato(stato);
    }

    private void aggiornaStatoOrdineResponse(OrdineResponse response, Stato stato) {
        response.setStato(stato);
    }

}
