package com.example.gestione_ordini.mapper;

import com.example.gestione_ordini.model.request.OrdineHistoryRequest;
import com.example.gestione_ordini.model.response.OrdineHistoryResponse;
import com.example.gestione_ordini.repository.model.OrdineHistory;
import org.springframework.stereotype.Component;

@Component
public class OrdineHistoryMapper {

    public OrdineHistory toOrdineHistory(OrdineHistoryRequest request) {
        OrdineHistory ordineHistory = new OrdineHistory();

        ordineHistory.setOrdineId(request.ordineId());
        ordineHistory.setCodiceOrdine(request.codiceOrdine());
        ordineHistory.setUsername(request.username());
        ordineHistory.setOperazione(request.operazione());
        ordineHistory.setStatoPrecedente(request.statoPrecedente());
        ordineHistory.setStatoNuovo(request.statoNuovo());
        ordineHistory.setDescrizione(request.descrizione());
        ordineHistory.setTimestamp(request.timestamp());

        return ordineHistory;
    }

    public OrdineHistoryResponse toResponse(OrdineHistory ordineHistory) {
        return new OrdineHistoryResponse(
                ordineHistory.getId(),
                ordineHistory.getOrdineId(),
                ordineHistory.getCodiceOrdine(),
                ordineHistory.getUsername(),
                ordineHistory.getOperazione(),
                ordineHistory.getStatoPrecedente(),
                ordineHistory.getStatoNuovo(),
                ordineHistory.getDescrizione(),
                ordineHistory.getTimestamp()
        );
    }
}
