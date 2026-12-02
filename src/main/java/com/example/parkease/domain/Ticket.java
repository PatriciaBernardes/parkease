package com.example.parkease.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 10)
    private String placa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoVeiculo tipoVeiculo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoTarifa tipoTarifa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusTicket status;

    @Column(nullable = false)
    private LocalDateTime entrada;

    private LocalDateTime saida;

    @Column(precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, length = 10)
    private String vaga;

    protected Ticket() {
        // construtor vazio exigido pelo JPA
    }

    /** Única forma pública de nascer um Ticket. */
    public static Builder builder() {
        return new Builder();
    }

    /** Chamado pela facade na saída do veículo. */
    public void fechar(LocalDateTime saida, BigDecimal valor) {
        this.saida = saida;
        this.valor = valor;
        this.status = StatusTicket.FECHADO;
    }

    public static class Builder {

        private final Ticket ticket = new Ticket();

        public Builder placa(String placa) {
            ticket.placa = placa == null ? null : placa.trim().toUpperCase();
            return this;
        }

        public Builder tipoVeiculo(TipoVeiculo tipo) {
            ticket.tipoVeiculo = tipo;
            return this;
        }

        public Builder tipoTarifa(TipoTarifa tipo) {
            ticket.tipoTarifa = tipo;
            return this;
        }

        public Builder vaga(String codigoVaga) {
            ticket.vaga = codigoVaga;
            return this;
        }

        public Builder entrada(LocalDateTime entrada) {
            ticket.entrada = entrada;
            return this;
        }

        public Ticket build() {
            if (ticket.placa == null || ticket.placa.isBlank()) {
                throw new IllegalArgumentException("Placa é obrigatória");
            }
            if (ticket.tipoVeiculo == null) {
                throw new IllegalArgumentException("Tipo de veículo é obrigatório");
            }
            if (ticket.vaga == null || ticket.vaga.isBlank()) {
                throw new IllegalArgumentException("Vaga é obrigatória");
            }
            if (ticket.tipoTarifa == null) {
                ticket.tipoTarifa = TipoTarifa.HORA;   // padrão
            }
            if (ticket.entrada == null) {
                ticket.entrada = LocalDateTime.now();  // padrão
            }
            ticket.status = StatusTicket.ABERTO;
            return ticket;
        }
    }

    public Long getId() { return id; }
    public String getPlaca() { return placa; }
    public TipoVeiculo getTipoVeiculo() { return tipoVeiculo; }
    public TipoTarifa getTipoTarifa() { return tipoTarifa; }
    public StatusTicket getStatus() { return status; }
    public LocalDateTime getEntrada() { return entrada; }
    public LocalDateTime getSaida() { return saida; }
    public BigDecimal getValor() { return valor; }
    public String getVaga() { return vaga; }
}