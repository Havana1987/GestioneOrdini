package com.example.gestione_ordini.repository.model;

import com.example.gestione_ordini.model.enums.Stato;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordini")
@NoArgsConstructor
@Getter
@Setter
public class OrdineEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codice_ordine")
    private String codiceOrdine;

    @Column(name = "data_ordine")
    private LocalDateTime dataOrdine;

    @Column(name = "totale")
    private double totale;

    @Enumerated(EnumType.STRING)
    @Column(name = "stato")
    private Stato stato;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private ClienteEntity cliente;

    @OneToMany(mappedBy = "ordine", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RigaOrdineEntity> righeOrdine = new ArrayList<>();

}
