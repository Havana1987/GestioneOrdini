package com.example.gestione_ordini.mapper;

import com.example.gestione_ordini.model.request.ProdottoRequest;
import com.example.gestione_ordini.model.response.ProdottoResponse;
import com.example.gestione_ordini.repository.model.ProdottoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProdottoMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "codice", target = "codice")
    @Mapping(source = "nome", target = "nome")
    @Mapping(source = "descrizione", target = "descrizione")
    @Mapping(source = "prezzo", target = "prezzo")
    @Mapping(source = "disponibile", target = "disponibile")
    ProdottoResponse toResponse(ProdottoEntity prodotto);

    List<ProdottoResponse> toDtoList(List<ProdottoEntity> prodotti);

    @Mapping(target = "id", ignore = true)
    ProdottoEntity toEntity(ProdottoRequest dto);
}
