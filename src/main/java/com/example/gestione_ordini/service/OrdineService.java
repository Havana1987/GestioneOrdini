package com.example.gestione_ordini.service;

import com.example.gestione_ordini.exceptions.AppException;
import com.example.gestione_ordini.exceptions.ItemNotFoundException;
import com.example.gestione_ordini.exceptions.ResourceConflictException;
import com.example.gestione_ordini.mapper.OrdineMapper;
import com.example.gestione_ordini.model.request.AggiornaStatoOrdineRequest;
import com.example.gestione_ordini.model.request.OrdineRequest;
import com.example.gestione_ordini.model.response.OrdineResponse;
import com.example.gestione_ordini.model.enums.Stato;
import com.example.gestione_ordini.repository.OrdineRepository;
import com.example.gestione_ordini.repository.model.OrdineEntity;
import com.example.gestione_ordini.service.dto.StatisticheDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static com.example.gestione_ordini.model.enums.Stato.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrdineService {
    private final OrdineRepository ordineRepository;

    private final OrdineMapper ordineMapper;

    public OrdineResponse createOrdine(OrdineRequest ordineRequestDto){
        OrdineEntity ordine = new OrdineEntity();

        ordine.setCodiceOrdine(generaCodiceOrdine());
        ordine.setDataOrdine(LocalDateTime.now());
        ordine.setNomeCliente(ordineRequestDto.getNomeCliente());
        ordine.setCognomeCliente(ordineRequestDto.getCognomeCliente());
        ordine.setEmailCliente(ordineRequestDto.getEmailCliente());
        ordine.setTelefonoCliente(ordineRequestDto.getTelefonoCliente());
        ordine.setIndirizzoSpedizione(ordineRequestDto.getIndirizzoSpedizione());
        ordine.setCittaSpedizione(ordineRequestDto.getCittaSpedizione());
        ordine.setCap(ordineRequestDto.getCap());
        ordine.setProdotto(ordineRequestDto.getProdotto());
        ordine.setQuantita(ordineRequestDto.getQuantita());
        ordine.setPrezzoUnitario(ordineRequestDto.getPrezzoUnitario());
        ordine.setTotale(calcolaTotale(ordineRequestDto.getPrezzoUnitario(), ordineRequestDto.getQuantita()));
        ordine.setStato(RICEVUTO);

        return ordineMapper.toResponse(ordineRepository.saveAndFlush(ordine));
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
            ordini = ordineRepository.findByStatus(stato);
        }

        return ordineMapper.toDtoList(ordini);
    }

    public OrdineResponse updateOrderStatus(Long id, AggiornaStatoOrdineRequest newOrder) {
        OrdineEntity order = findOrder(id);

        verificaCambioStato(order.getStato(), newOrder.getStato());

        order.setStato(newOrder.getStato());

        return ordineMapper.toResponse(ordineRepository.save(order));
    }

    public List<StatisticheDTO> statistiche() {
        return ordineRepository.countOrdiniPerStato();
    }

    private double calcolaTotale(double prezzoUni, int quantita) {
        return prezzoUni * quantita;
    }

    private String generaCodiceOrdine() {
        return java.util.UUID.randomUUID().toString().replace("-", "");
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
                .orElseThrow(() -> new AppException("Ordine " + id + " not found", HttpStatus.NOT_FOUND));
    }
}
