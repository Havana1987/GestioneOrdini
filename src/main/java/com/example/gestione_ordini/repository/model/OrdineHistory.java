package com.example.gestione_ordini.repository.model;

import com.example.gestione_ordini.model.enums.Operazione;
import com.example.gestione_ordini.model.enums.Stato;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "ordine_history")
public class OrdineHistory {
    @Id
    private String id;

    private Long ordineId;

    private String codiceOrdine;

    private String username;

    private Operazione operazione;

    private Stato statoPrecedente;

    private Stato statoNuovo;

    private String descrizione;

    private LocalDateTime timestamp;
}
