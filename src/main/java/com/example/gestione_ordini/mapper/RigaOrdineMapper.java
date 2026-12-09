package com.example.gestione_ordini.mapper;

import com.example.gestione_ordini.model.response.RigaOrdineResponse;
import com.example.gestione_ordini.repository.model.RigaOrdineEntity;
import com.example.gestione_ordini.service.dto.ProdottoPerOrdineRequestDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RigaOrdineMapper {
    @Mapping(source = "prodotto.id", target = "prodottoId")
    @Mapping(source = "prodotto.nome", target = "nome")
    RigaOrdineResponse toResponse(RigaOrdineEntity rigaOrdineEntity);

    List<RigaOrdineResponse> toDtoList(List<RigaOrdineEntity> righeOrdine);

    @Mapping(target = "id", ignore = true)
    @Mapping(source = "quantita", target = "quantita")
    RigaOrdineEntity toEntity(ProdottoPerOrdineRequestDto dto);

    @AfterMapping
    default void calcolaTotaleRiga(@MappingTarget RigaOrdineEntity entity) {
        entity.setTotaleRiga(entity.getPrezzoUnitario() * entity.getQuantita());
    }
}
