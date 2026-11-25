package com.example.gestione_ordini.mapper;

import com.example.gestione_ordini.model.request.OrdineRequest;
import com.example.gestione_ordini.model.response.OrdineResponse;
import com.example.gestione_ordini.repository.model.OrdineEntity;
import org.mapstruct.*;

import java.util.List;
import java.time.LocalDateTime;
import com.example.gestione_ordini.model.enums.Stato;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
        imports = {LocalDateTime.class, Stato.class})
public interface OrdineMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "codiceOrdine", target = "codiceOrdine")
    @Mapping(source = "dataOrdine", target = "dataOrdine")
    @Mapping(source = "nomeCliente", target = "nomeCliente")
    @Mapping(source = "cognomeCliente", target = "cognomeCliente")
    @Mapping(source = "emailCliente", target = "emailCliente")
    @Mapping(source = "telefonoCliente", target = "telefonoCliente")
    @Mapping(source = "indirizzoSpedizione", target = "indirizzoSpedizione")
    @Mapping(source = "cittaSpedizione", target = "cittaSpedizione")
    @Mapping(source = "cap", target = "cap")
    @Mapping(source = "prodotto", target = "prodotto")
    @Mapping(source = "quantita", target = "quantita")
    @Mapping(source = "prezzoUnitario", target = "prezzoUnitario")
    @Mapping(source = "totale", target = "totale")
    @Mapping(source = "stato", target = "stato")
    OrdineResponse toResponse(OrdineEntity entity);

    List<OrdineResponse> toDtoList(List<OrdineEntity> ordini);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "codiceOrdine", ignore = true)
    @Mapping(target = "dataOrdine", expression = "java(LocalDateTime.now())")
    @Mapping(target = "stato", expression = "java(Stato.RICEVUTO)")
    @Mapping(target = "totale", ignore = true)
    OrdineEntity toEntity(OrdineRequest dto);

    @AfterMapping
    default void calcolaCampiAggiuntivi(OrdineRequest dto, @MappingTarget OrdineEntity entity) {
        entity.setTotale(dto.getPrezzoUnitario() * dto.getQuantita());
    }

}
