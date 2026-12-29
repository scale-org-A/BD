package com.mycompany.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "partidas")
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(cascade = CascadeType.PERSIST)
    private Selecao selecaoCasa;

    @ManyToOne(cascade = CascadeType.PERSIST)
    private Selecao selecaoVisitante;

    private LocalDateTime dataHora;

    private Integer golsCasa;

    private Integer golsVisitante;

    private boolean encerrada;

    public Partida() {
    }

    public Partida(Selecao selecaoCasa, Selecao selecaoVisitante, LocalDateTime dataHora) {
        this.selecaoCasa = selecaoCasa;
        this.selecaoVisitante = selecaoVisitante;
        this.dataHora = dataHora;
        this.encerrada = false;
    }

    public Long getId() {
        return id;
    }

    public Selecao getSelecaoCasa() {
        return selecaoCasa;
    }

    public Selecao getSelecaoVisitante() {
        return selecaoVisitante;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public Integer getGolsCasa() {
        return golsCasa;
    }

    public Integer getGolsVisitante() {
        return golsVisitante;
    }

    public boolean isEncerrada() {
        return encerrada;
    }

    public void setResultado(int golsCasa, int golsVisitante) {
        this.golsCasa = golsCasa;
        this.golsVisitante = golsVisitante;
        this.encerrada = true;
    }
}
