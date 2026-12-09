package com.example.gestione_ordini.service;

import com.example.gestione_ordini.exceptions.ItemNotFoundException;
import com.example.gestione_ordini.mapper.ProdottoMapper;
import com.example.gestione_ordini.model.request.ProdottoRequest;
import com.example.gestione_ordini.model.response.ProdottoResponse;
import com.example.gestione_ordini.repository.ProdottoRepository;
import com.example.gestione_ordini.repository.model.ProdottoEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProdottoService {
    private final ProdottoRepository prodottoRepository;

    private final ProdottoMapper prodottoMapper;

    public ProdottoResponse createProdotto(ProdottoRequest prodottoRequestDto) {
        ProdottoEntity prodotto = prodottoMapper.toEntity(prodottoRequestDto);

        ProdottoEntity saved = prodottoRepository.saveAndFlush(prodotto);
        return prodottoMapper.toResponse(saved);
    }

    public ProdottoResponse getProdottoById(Long id){
        ProdottoEntity prodottoEntity = prodottoRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Prodotto " + id + " not found"));
        return prodottoMapper.toResponse(prodottoEntity);
    }

    public List<ProdottoResponse> getAvailableProducts() {
        List<ProdottoEntity> prodotti = prodottoRepository.findAvailableProducts();

        return prodottoMapper.toDtoList(prodotti);
    }
}
