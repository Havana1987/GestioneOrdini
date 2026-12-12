package com.example.gestione_ordini.ordini;

import com.example.gestione_ordini.controller.OrdiniController;
import com.example.gestione_ordini.exceptions.ItemNotFoundException;
import com.example.gestione_ordini.exceptions.ResourceConflictException;
import com.example.gestione_ordini.model.enums.Stato;
import com.example.gestione_ordini.model.request.AggiornaStatoOrdineRequest;
import com.example.gestione_ordini.model.request.OrdineRequest;
import com.example.gestione_ordini.model.response.OrdineResponse;
import com.example.gestione_ordini.model.response.RigaOrdineResponse;
import com.example.gestione_ordini.service.OrdineService;
import com.example.gestione_ordini.service.dto.ClientePerOrdineResponseDto;
import com.example.gestione_ordini.service.dto.ProdottoPerOrdineRequestDto;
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

@WebMvcTest(OrdiniController.class)
public class OrdiniControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private OrdineService ordineService;

    // CREAZIONE ORDINE E CALCOLO TOTALE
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
                .andExpect(jsonPath("$.cliente.nome").value("Stefano"))
                .andExpect(jsonPath("$.totale").value(2143));
    }

    //RECUPERO ORDINE ESISTENTE
    @Test
    void getOrdine_200() throws Exception {
        OrdineResponse ordineEstratto = new OrdineResponse();
        setDatiOrdineResponse(ordineEstratto, 1L, "fhddfjhfdjkshfjksdhkhkfdshk", LocalDateTime.now(), 0, Stato.RICEVUTO, "Stefano");

        when(ordineService.getOrdineById(anyLong())).thenReturn(ordineEstratto);

        mockMvc.perform(get("/api/ordini/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.cliente.nome").value("Stefano"));
    }

    //RECUPERO ORDINE INESISTENTE
    @Test
    void cercaOrdine_404_ordine_non_trovato() throws Exception {

        when(ordineService.getOrdineById(6L))
                .thenThrow(new ItemNotFoundException("Ordine 6 not Found"));

        mockMvc.perform(get("/api/ordini/{id}", 6L))
                .andExpect((status().isNotFound()))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Elemento non trovato"));
    }

    //AGGIORNAMENTO STATO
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
                .andExpect(jsonPath("$.cliente.nome").value("Stefano"))
                .andExpect(jsonPath("$.stato").value("IN_LAVORAZIONE"));
    }

    //AGGIORNAMENTO STATO - TRANSIZIONE NON CONSENTITA
    @Test
    void aggiornaStato_409() throws Exception {
        AggiornaStatoOrdineRequest aggiornaStatoOrdineRequest = new AggiornaStatoOrdineRequest();
        aggiornaStatoOrdineRequest.setStato(Stato.RICEVUTO);

        OrdineResponse ordine1 = new OrdineResponse();
        setDatiOrdineResponse(ordine1, 1L, "fhddfjhfdjkshfjksdhkhkfdshk", LocalDateTime.now(), 0, Stato.IN_LAVORAZIONE, "Stefano");

        when(ordineService.updateOrderStatus(anyLong(), any(AggiornaStatoOrdineRequest.class)))
                .thenThrow(new ResourceConflictException("Transizione non consentita da " + ordine1.getStato() + " a " + aggiornaStatoOrdineRequest.getStato()));

        mockMvc.perform(patch("/api/ordini/{id}/stato", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(aggiornaStatoOrdineRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Passaggio di stato non consentito"));
    }

    //TEST GIA' PRESENTE NELL'ESERCITAZIONE 1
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

    //TEST GIA' PRESENTE NELL'ESERCITAZIONE 1
    @Test
    void getListaOrdiniFiltratiPerCliente() throws Exception {
        OrdineResponse ordine1 = new OrdineResponse();
        setDatiOrdineResponse(ordine1, 1L, "fhddfjhfdjkshfjksdhkhkfdshk", LocalDateTime.now(), 0, Stato.RICEVUTO, "Stefano");
        OrdineResponse ordine2 = new OrdineResponse();
        setDatiOrdineResponse(ordine2, 2L, "ghjshsdhjkfsdjkhfjkdshfjksd", LocalDateTime.now(), 0, Stato.IN_LAVORAZIONE, "Stefano");
        List<OrdineResponse> listaOrdini = new ArrayList<>();
        listaOrdini.add(ordine1);
        listaOrdini.add(ordine2);

        when(ordineService.getOrdiniByClienteId(anyLong())).thenReturn(listaOrdini);

        mockMvc.perform(get("/api/ordini/clienti/{clienteId}", 1))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].cliente.nome").value("Stefano"))
                .andExpect(jsonPath("$[0].stato").value("RICEVUTO"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].cliente.nome").value("Stefano"))
                .andExpect(jsonPath("$[1].stato").value("IN_LAVORAZIONE"));
    }

    //TEST GIA' PRESENTE NELL'ESERCITAZIONE 1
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
                .andExpect(jsonPath("$[0].cliente.nome").value("Stefano"));
    }

    //TEST GIA' PRESENTE NELL'ESERCITAZIONE 1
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
                .andExpect(jsonPath("$[0].cliente.nome").value("Stefano"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].cliente.nome").value("Giulio"));
    }

    private void setDatiOrdineRequest(OrdineRequest request) {
        ProdottoPerOrdineRequestDto prodotto1 = new ProdottoPerOrdineRequestDto();
        prodotto1.setProdottoId(1L);
        prodotto1.setQuantita(2);
        ProdottoPerOrdineRequestDto prodotto2 = new ProdottoPerOrdineRequestDto();
        prodotto2.setProdottoId(2L);
        prodotto2.setQuantita(3);
        List<ProdottoPerOrdineRequestDto> prodotti = new ArrayList<>();
        prodotti.add(prodotto1);
        prodotti.add(prodotto2);

        request.setClienteId(1L);
        request.setProdotti(prodotti);
    }

    private void setDatiOrdineResponse(OrdineResponse response, Long id, String codiceOrdine, LocalDateTime dataOrdine, double totale, Stato stato, String nomeCliente) {
        ClientePerOrdineResponseDto cliente = new ClientePerOrdineResponseDto();
        cliente.setId(1L);
        cliente.setNome(nomeCliente);
        cliente.setCognome("Bianchi");

        RigaOrdineResponse rigaOrdine1 = new RigaOrdineResponse();
        rigaOrdine1.setProdottoId(1L);
        rigaOrdine1.setNome("Notebook");
        rigaOrdine1.setPrezzoUnitario(799.00);
        rigaOrdine1.setQuantita(2);
        rigaOrdine1.setTotaleRiga(calcolaTotaleRiga(rigaOrdine1.getPrezzoUnitario(), rigaOrdine1. getQuantita()));

        RigaOrdineResponse rigaOrdine2 = new RigaOrdineResponse();
        rigaOrdine2.setProdottoId(2L);
        rigaOrdine2.setNome("Smartphone");
        rigaOrdine2.setPrezzoUnitario(545.00);
        rigaOrdine2.setQuantita(1);
        rigaOrdine2.setTotaleRiga(calcolaTotaleRiga(rigaOrdine2.getPrezzoUnitario(), rigaOrdine2. getQuantita()));

        List<RigaOrdineResponse> righeOrdine = new ArrayList<>();
        righeOrdine.add(rigaOrdine1);
        righeOrdine.add(rigaOrdine2);

        response.setId(id);
        response.setCodiceOrdine(codiceOrdine);
        response.setDataOrdine(dataOrdine);
        response.setTotale(totale);
        response.setStato(stato);
        response.setCliente(cliente);
        response.setProdotti(righeOrdine);
        response.setTotale(calcolaTotaleOrdine(righeOrdine));
    }

    private double calcolaTotaleRiga(double prezzoUnitario, int quantita) {
        return prezzoUnitario * quantita;
    }

    private double calcolaTotaleOrdine(List<RigaOrdineResponse> righeOrdine) {
        if (righeOrdine == null || righeOrdine.isEmpty()) {
            return 0.0;
        }

        return righeOrdine.stream()
                .mapToDouble(RigaOrdineResponse::getTotaleRiga)
                .sum();
    }

    private void aggiornaStatoOrdineResponse(OrdineResponse response, Stato stato) {
        response.setStato(stato);
    }

}
