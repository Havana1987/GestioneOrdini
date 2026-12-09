package com.example.gestione_ordini.mapper;

import com.example.gestione_ordini.model.request.ClienteRequest;
import com.example.gestione_ordini.model.response.ClienteResponse;
import com.example.gestione_ordini.repository.model.ClienteEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ClienteMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "nome", target = "nome")
    @Mapping(source = "cognome", target = "cognome")
    @Mapping(source = "email", target = "email")
    @Mapping(source = "telefono", target = "telefono")
    @Mapping(source = "indirizzo", target = "indirizzo")
    @Mapping(source = "citta", target = "citta")
    @Mapping(source = "cap", target = "cap")
    ClienteResponse toResponse(ClienteEntity cliente);

    List<ClienteResponse> toDtoList(List<ClienteEntity> clienti);

    @Mapping(target = "id", ignore = true)
    ClienteEntity toEntity(ClienteRequest dto);
}
