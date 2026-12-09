package com.example.gestione_ordini.model.response;


import com.example.gestione_ordini.model.enums.Operazione;
import com.example.gestione_ordini.model.enums.Stato;

import java.time.LocalDateTime;

public record OrdineHistoryResponse(
        String id,

        Long ordineId,

        String codiceOrdine,

        String username,

        Operazione operazione,

        Stato statoPrecedente,

        Stato statoNuovo,

        String descrizione,

        LocalDateTime timestamp
) {
}
