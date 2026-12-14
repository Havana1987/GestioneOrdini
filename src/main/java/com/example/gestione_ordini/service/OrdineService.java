package com.example.gestione_ordini.service;

import com.example.gestione_ordini.exceptions.AccessDeniedException;
import com.example.gestione_ordini.exceptions.ItemNotFoundException;
import com.example.gestione_ordini.exceptions.ResourceConflictException;
import com.example.gestione_ordini.mapper.OrdineHistoryMapper;
import com.example.gestione_ordini.mapper.OrdineMapper;
import com.example.gestione_ordini.model.enums.Operazione;
import com.example.gestione_ordini.model.request.AggiornaStatoOrdineRequest;
import com.example.gestione_ordini.model.request.OrdineHistoryRequest;
import com.example.gestione_ordini.model.request.OrdineRequest;
import com.example.gestione_ordini.model.response.OrdineResponse;
import com.example.gestione_ordini.model.enums.Stato;
import com.example.gestione_ordini.repository.ClienteRepository;
import com.example.gestione_ordini.repository.OrdineHistoryRepository;
import com.example.gestione_ordini.repository.OrdineRepository;
import com.example.gestione_ordini.repository.ProdottoRepository;
import com.example.gestione_ordini.repository.model.*;
import com.example.gestione_ordini.service.dto.ProdottoPerOrdineRequestDto;
import com.example.gestione_ordini.service.dto.StatisticheDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.example.gestione_ordini.model.enums.Stato.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrdineService {
    private final OrdineRepository ordineRepository;

    private final ClienteRepository clienteRepository;

    private final ProdottoRepository prodottoRepository;

    private final OrdineHistoryRepository ordineHistoryRepository;

    private final OrdineMapper ordineMapper;

    private final OrdineHistoryMapper ordineHistoryMapper;

    @Transactional
    public OrdineResponse createOrdine(OrdineRequest ordineRequestDto) {

        ClienteEntity cliente = clienteRepository.findById(ordineRequestDto.getClienteId())
                .orElseThrow(() -> new ItemNotFoundException("Cliente " + ordineRequestDto.getClienteId() + " not found"));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            String ownerUsername = cliente.getEmail();
            if (!ownerUsername.equals(auth.getName())) {
                throw new AccessDeniedException("Non puoi creare ordini per un altro cliente");
            }
        }

        OrdineEntity ordine = ordineMapper.toEntity(ordineRequestDto);
        ordine.setCodiceOrdine(generaCodiceOrdine());

        ordine.setCliente(cliente);

        double totaleOrdine = 0.0;

        for (int i = 0; i < ordineRequestDto.getProdotti().size(); i++) {
            ProdottoPerOrdineRequestDto dto = ordineRequestDto.getProdotti().get(i);
            RigaOrdineEntity riga = ordine.getRigheOrdine().get(i);

            ProdottoEntity prodotto = prodottoRepository.findById(dto.getProdottoId())
                    .filter(ProdottoEntity::isDisponibile)
                    .orElseThrow(() -> new ItemNotFoundException("Prodotto " + dto.getProdottoId() + " non trovato o non disponibile"));

            double prezzoUnitario = prodotto.getPrezzo();
            double totaleRiga = prezzoUnitario * riga.getQuantita();

            riga.setProdotto(prodotto);
            riga.setPrezzoUnitario(prezzoUnitario);
            riga.setTotaleRiga(totaleRiga);

            totaleOrdine += totaleRiga;
        }

        ordine.setTotale(totaleOrdine);

        OrdineEntity saved = ordineRepository.saveAndFlush(ordine);

        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        OrdineHistoryRequest storicoRequest = ordineHistoryRequest(saved.getId(), saved.getCodiceOrdine(), username, Operazione.CREAZIONE, null, null, "Creazione dell'ordine", LocalDateTime.now());
        ordineHistoryRepository.save(ordineHistoryMapper.toOrdineHistory(storicoRequest));
        return ordineMapper.toResponse(saved);
    }

    public OrdineResponse getOrdineById(Long id) {
        OrdineEntity ordineEntity = ordineRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Ordine " + id + " not found"));
        return ordineMapper.toResponse(ordineEntity);
    }

    public List<OrdineResponse> getOrders(Stato stato) {
        List<OrdineEntity> ordini;

        if (stato == null) {
            ordini = ordineRepository.findAll();
        } else {
            ordini = ordineRepository.findByStato(stato);
        }

        return ordineMapper.toDtoList(ordini);
    }

    @Transactional
    public OrdineResponse updateOrderStatus(Long id, AggiornaStatoOrdineRequest newOrder) {
        OrdineEntity order = findOrder(id);

        Stato vecchioStato = order.getStato();

        verificaCambioStato(order.getStato(), newOrder.getStato());

        order.setStato(newOrder.getStato());

        OrdineResponse updatedOrder = ordineMapper.toResponse(ordineRepository.save(order));

        String descrizione = "Modifica dello stato dell'ordine " + order.getCodiceOrdine() + " da " + vecchioStato + " a " + order.getStato();

        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        OrdineHistoryRequest storicoRequest = ordineHistoryRequest(updatedOrder.getId(), updatedOrder.getCodiceOrdine(), username, !order.getStato().equals(ANNULLATO) ? Operazione.CAMBIO_STATO : Operazione.ANNULLAMENTO, vecchioStato, order.getStato(), descrizione, LocalDateTime.now());
        ordineHistoryRepository.save(ordineHistoryMapper.toOrdineHistory(storicoRequest));

        return updatedOrder;
    }

    public List<StatisticheDTO> statistiche() {
        return ordineRepository.countOrdiniPerStato();
    }

    public List<OrdineResponse> getOrdiniByClienteId(Long clienteId) {
        List<OrdineEntity> ordiniCliente = ordineRepository.findByClienteId(clienteId);

        return ordineMapper.toDtoList(ordiniCliente);
    }

    @Transactional(readOnly = true)
    public List<OrdineResponse> findOrdiniByUsername(String username, Stato stato) {

        return ordineRepository.findByClienteEmailIgnoreCaseOrderByDataOrdineDesc(username, stato)
                .stream()
                .filter(ordine -> stato == null || ordine.getStato().equals(stato))
                .map(ordineMapper::toResponse)
                .toList();
    }

    private String generaCodiceOrdine() {
        String provvisorio = java.util.UUID.randomUUID().toString().replace("-", "");
        return "ORD-" + provvisorio.substring(0, 8);
    }

    public void verificaCambioStato(Stato statoAttuale, Stato nuovoStato) {
        boolean transizioneValida = switch (statoAttuale) {
            case RICEVUTO         -> nuovoStato == IN_LAVORAZIONE || nuovoStato == ANNULLATO;
            case IN_LAVORAZIONE -> nuovoStato == SPEDITO || nuovoStato == ANNULLATO;
            case SPEDITO, ANNULLATO -> false;
        };

        if (!transizioneValida) {
            throw new ResourceConflictException("Transizione non consentita da " + statoAttuale + " a " + nuovoStato);
        }
    }

    private OrdineEntity findOrder(Long id) {
        return ordineRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Ordine " + id + " not found"));
    }

    private OrdineHistoryRequest ordineHistoryRequest(Long ordineId,
                                               String codiceOrdine,
                                               String username,
                                               Operazione operazione,
                                               Stato statoPrecedente,
                                               Stato statoNuovo,
                                               String descrizione,
                                               LocalDateTime timestamp) {
        return new OrdineHistoryRequest(ordineId, codiceOrdine, username, operazione, statoPrecedente, statoNuovo, descrizione, timestamp);
    }
}
