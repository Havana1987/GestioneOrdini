package com.example.gestione_ordini.service;

import com.example.gestione_ordini.client.AddressClient;
import com.example.gestione_ordini.exceptions.InvalidCapException;
import com.example.gestione_ordini.exceptions.ItemNotFoundException;
import com.example.gestione_ordini.mapper.ClienteMapper;
import com.example.gestione_ordini.model.request.ClienteRequest;
import com.example.gestione_ordini.model.response.AddressResponse;
import com.example.gestione_ordini.model.response.ClienteResponse;
import com.example.gestione_ordini.repository.ClienteRepository;
import com.example.gestione_ordini.repository.model.ClienteEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClienteService {
    private final ClienteRepository clienteRepository;

    private final ClienteMapper clienteMapper;

    private final AddressClient addressClient;

    public ClienteResponse createCliente(ClienteRequest clienteRequestDto) {
        AddressResponse addressInfo = addressClient.verificaCap(clienteRequestDto.getCap());

        if (addressInfo == null || !Boolean.TRUE.equals(addressInfo.isValido())) {
            throw new InvalidCapException("Il CAP inserito non è valido: " + clienteRequestDto.getCap());
        }

        ClienteEntity cliente = clienteMapper.toEntity(clienteRequestDto);

        ClienteEntity saved = clienteRepository.saveAndFlush(cliente);
        return clienteMapper.toResponse(saved);
    }

    public ClienteResponse getClienteById(Long id) {
        ClienteEntity clienteEntity = clienteRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Cliente " + id + " not found"));
        return clienteMapper.toResponse(clienteEntity);
    }

    public List<ClienteResponse> getCustomers() {
        List<ClienteEntity> clienti = clienteRepository.findAll();

        return clienteMapper.toDtoList(clienti);
    }
}
