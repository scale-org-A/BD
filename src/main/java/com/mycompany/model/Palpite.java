package com.mycompany.model;

import jakarta.persistence.*;

@Entity
@Table(
    name = "palpites",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"usuario_id", "partida_id"})
    }
)
public class Palpite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Usuario usuario;

    @ManyToOne
    private Partida partida;

    private int golsCasa;

    private int golsVisitante;

    private int pontos;

    public Palpite() {
    }

    public Palpite(Usuario usuario, Partida partida, int golsCasa, int golsVisitante) {
        this.usuario = usuario;
        this.partida = partida;
        this.golsCasa = golsCasa;
        this.golsVisitante = golsVisitante;
        this.pontos = 0;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Partida getPartida() {
        return partida;
    }

    public int getGolsCasa() {
        return golsCasa;
    }

    public int getGolsVisitante() {
        return golsVisitante;
    }

    public int getPontos() {
        return pontos;
    }

    public void setPontos(int pontos) {
        this.pontos = pontos;
    }
}
