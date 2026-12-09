package com.example.gestione_ordini.mapper;

import com.example.gestione_ordini.model.request.OrdineRequest;
import com.example.gestione_ordini.model.response.OrdineResponse;
import com.example.gestione_ordini.repository.model.OrdineEntity;
import com.example.gestione_ordini.repository.model.RigaOrdineEntity;
import org.mapstruct.*;

import java.util.List;
import java.time.LocalDateTime;
import com.example.gestione_ordini.model.enums.Stato;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {RigaOrdineMapper.class},
        imports = {LocalDateTime.class, Stato.class})
public interface OrdineMapper {

    @Mapping(source = "righeOrdine", target = "prodotti")
    @Mapping(source = "righeOrdine", target = "totale", qualifiedByName = "calcolaTotaleOrdine")
    OrdineResponse toResponse(OrdineEntity entity);

    List<OrdineResponse> toDtoList(List<OrdineEntity> ordini);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "codiceOrdine", ignore = true)
    @Mapping(target = "dataOrdine", expression = "java(LocalDateTime.now())")
    @Mapping(target = "totale", ignore = true)
    @Mapping(target = "stato", expression = "java(Stato.RICEVUTO)")
    @Mapping(target = "cliente", ignore = true)
    @Mapping(source = "prodotti", target = "righeOrdine")
    OrdineEntity toEntity(OrdineRequest dto);

    @Named("calcolaTotaleOrdine")
    default double calcolaTotaleOrdine(List<RigaOrdineEntity> righe) {
        if (righe == null || righe.isEmpty()) {
            return 0.0;
        }
        return righe.stream()
                .mapToDouble(RigaOrdineEntity::getTotaleRiga)
                .sum();
    }

    @AfterMapping
    default void collegaRigheOrdine(@MappingTarget OrdineEntity ordine) {
        if (ordine.getRigheOrdine() != null) {
            ordine.getRigheOrdine().forEach(riga -> riga.setOrdine(ordine));
        }
    }

}
