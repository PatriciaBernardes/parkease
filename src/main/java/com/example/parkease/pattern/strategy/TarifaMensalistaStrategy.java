package com.example.parkease.pattern.strategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.example.parkease.domain.Ticket;
import com.example.parkease.domain.TipoTarifa;
import com.example.parkease.domain.TipoVeiculo;

@Component
public class TarifaMensalistaStrategy implements TarifaStrategy {

    private static final BigDecimal MENSAL_CARRO = new BigDecimal("300.00");
    private static final BigDecimal MENSAL_MOTO = new BigDecimal("180.00");

    @Override
    public TipoTarifa tipo() {
        return TipoTarifa.MENSALISTA;
    }

    @Override
    public BigDecimal calcular(Ticket ticket, LocalDateTime saida) {
        // mensalista paga o valor fixo, independente do tempo de permanência
        return ticket.getTipoVeiculo() == TipoVeiculo.CARRO
                ? MENSAL_CARRO
                : MENSAL_MOTO;
    }
}