package com.example.parkease.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vagas")
public class Vaga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoVeiculo tipoVeiculo;

    @Column(nullable = false)
    private boolean ocupada;

    protected Vaga() {
        // construtor vazio exigido pelo JPA
    }

    public Vaga(String codigo, TipoVeiculo tipoVeiculo) {
        this.codigo = codigo;
        this.tipoVeiculo = tipoVeiculo;
        this.ocupada = false;
    }

    public void ocupar() {
        this.ocupada = true;
    }

    public void liberar() {
        this.ocupada = false;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public TipoVeiculo getTipoVeiculo() { return tipoVeiculo; }
    public boolean isOcupada() { return ocupada; }
}