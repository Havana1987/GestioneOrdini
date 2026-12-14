package com.example.gestione_ordini.testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.in;

import com.example.gestione_ordini.model.request.OrdineRequest;
import com.example.gestione_ordini.model.response.OrdineResponse;
import com.example.gestione_ordini.repository.ClienteRepository;
import com.example.gestione_ordini.repository.OrdineHistoryRepository;
import com.example.gestione_ordini.repository.OrdineRepository;
import com.example.gestione_ordini.repository.ProdottoRepository;
import com.example.gestione_ordini.repository.model.ClienteEntity;
import com.example.gestione_ordini.repository.model.OrdineEntity;
import com.example.gestione_ordini.repository.model.OrdineHistory;
import com.example.gestione_ordini.repository.model.ProdottoEntity;
import com.example.gestione_ordini.service.OrdineService;
import com.example.gestione_ordini.service.dto.ProdottoPerOrdineRequestDto;
import jakarta.persistence.EntityNotFoundException;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.nio.file.AccessDeniedException;
import java.util.List;

public class OrdineIntegrationIt extends AbstractIntegrationTest{

    @Autowired private DataSource dataSource;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private ProdottoRepository prodottoRepository;
    @Autowired private OrdineRepository ordineRepository;
    @Autowired private OrdineService ordineService;
    @Autowired private OrdineHistoryRepository ordineHistoryRepository;

    @BeforeEach
    void pulisciDatabase() {
        ordineRepository.deleteAll();
        prodottoRepository.deleteAll();
        clienteRepository.deleteAll();
        ordineHistoryRepository.deleteAll();
    }

    @Test
    @DisplayName("1. Verifica applicazione migrazioni su database vuoto")
    void verificaMigrazioniDatabase() {
        Flyway flyway = Flyway.configure().dataSource(dataSource).load();
        assertThat(flyway.info().applied()).isNotEmpty();
        assertThat(flyway.info().pending()).isEmpty();
    }

    @Test
    @DisplayName("2. Creazione e persistenza di Cliente e Prodotto")
    void creazioneClienteEProdotto(){
        ClienteEntity cliente = new ClienteEntity();
        setDatiCliente(cliente, "Stefano", "Bianchi", "stefano.bianchi@abc.com", "0260845321", "Via Dei Gerani, 78", "Milano", "20100");
        clienteRepository.save(cliente);

        ProdottoEntity prodotto = new ProdottoEntity();
        setDatiProdotto(prodotto, "PROD-001", "Iphone 16", "Iphone 16 Pro 512GB Titanio", 558, true);
        prodottoRepository.save(prodotto);

        assertThat(cliente.getId()).isNotNull();
        assertThat(prodotto.getId()).isNotNull();
        assertThat(clienteRepository.findById(cliente.getId())).isPresent();
    }

    @Test
    @Transactional
    @WithMockUser(username = "stefano.rossi@abc.com", roles = {"USER"})
    @DisplayName("3. Ordine con più righe, relazioni, calcolo totale e storico MongoDB")
    void flussoCompletoOrdineEStorico() throws AccessDeniedException {
        ClienteEntity cliente = new ClienteEntity();
        setDatiCliente(cliente, "Stefano", "Rossi", "stefano.rossi@abc.com", "0260845322", "Via Dei Tulipani, 78", "Milano", "20100");
        clienteRepository.save(cliente);

        ProdottoEntity p1 = new ProdottoEntity();
        setDatiProdotto(p1, "PROD-001", "Iphone 16", "Iphone 16 Pro 512GB Titanio", 558, true);
        prodottoRepository.save(p1);
        ProdottoEntity p2 = new ProdottoEntity();
        setDatiProdotto(p2, "PROD-002", "Notebook", "Notebook Lenovo Thinkpad", 1550, true);
        prodottoRepository.save(p2);

        List<ProdottoPerOrdineRequestDto> righe = List.of(
            new ProdottoPerOrdineRequestDto(p1.getId(), 2),
            new ProdottoPerOrdineRequestDto(p2.getId(), 1)
        );

        OrdineRequest ordineRequestDto = new OrdineRequest();
        ordineRequestDto.setClienteId(cliente.getId());
        ordineRequestDto.setProdotti(righe);

        OrdineResponse ordineCreato = ordineService.createOrdine(ordineRequestDto);

        OrdineEntity ordineRecuperato = ordineRepository.findById(ordineCreato.getId())
                .orElseThrow(() -> new EntityNotFoundException("Ordine non trovato"));

        assertThat(ordineRecuperato.getCliente().getEmail()).isEqualTo("stefano.rossi@abc.com");
        assertThat(ordineRecuperato.getRigheOrdine()).hasSize(2);

        assertThat(ordineRecuperato.getTotale()).isEqualByComparingTo(2666.00);

        // Assert 3: Verifica salvataggio storico su MongoDB
        List<OrdineHistory> storico = ordineHistoryRepository.findByOrdineId(ordineCreato.getId());
        assertThat(storico).hasSize(1);
        assertThat(storico.get(0).getOrdineId()).isEqualByComparingTo(ordineCreato.getId());
    }

    private void setDatiCliente(ClienteEntity cliente, String nome, String cognome, String email, String telefono, String indirizzo, String citta, String cap) {
        cliente.setNome(nome);
        cliente.setCognome(cognome);
        cliente.setEmail(email);
        cliente.setTelefono(telefono);
        cliente.setIndirizzo(indirizzo);
        cliente.setCitta(citta);
        cliente.setCap(cap);
    }

    private void setDatiProdotto(ProdottoEntity prodotto, String codice, String nome, String descrizione, double prezzo, boolean diponibile) {
        prodotto.setCodice(codice);
        prodotto.setNome(nome);
        prodotto.setDescrizione(descrizione);
        prodotto.setPrezzo(prezzo);
        prodotto.setDisponibile(diponibile);
    }
}
