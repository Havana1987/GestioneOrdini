package com.example.gestione_ordini.repository.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "righe_ordine")
@NoArgsConstructor
@Getter
@Setter
public class RigaOrdineEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prodotto_id")
    private ProdottoEntity prodotto;

    @Column(name = "quantita")
    private int quantita;

    @Column(name = "prezzo_unitario")
    private double prezzoUnitario;

    @Column(name = "totale_riga")
    private double totaleRiga;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordine_id")
    private OrdineEntity ordine;
}
