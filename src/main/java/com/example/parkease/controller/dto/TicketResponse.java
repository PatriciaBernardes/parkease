package com.example.parkease.controller.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.parkease.domain.StatusTicket;
import com.example.parkease.domain.Ticket;
import com.example.parkease.domain.TipoTarifa;
import com.example.parkease.domain.TipoVeiculo;

public record TicketResponse(Long id,
                            String placa,
                            TipoVeiculo tipoVeiculo,
                            TipoTarifa tipoTarifa,
                            String vaga,
                            LocalDateTime entrada,
                            LocalDateTime saida,
                            BigDecimal valor,
                            StatusTicket status) {

    public static TicketResponse de(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getPlaca(),
                ticket.getTipoVeiculo(),
                ticket.getTipoTarifa(),
                ticket.getVaga(),
                ticket.getEntrada(),
                ticket.getSaida(),
                ticket.getValor(),
                ticket.getStatus());
    }
}