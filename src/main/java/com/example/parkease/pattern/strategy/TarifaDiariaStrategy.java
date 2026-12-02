package com.example.parkease.pattern.strategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Component;

import com.example.parkease.domain.Ticket;
import com.example.parkease.domain.TipoTarifa;
import com.example.parkease.domain.TipoVeiculo;

@Component
public class TarifaDiariaStrategy implements TarifaStrategy {

    private static final BigDecimal DIARIA_CARRO = new BigDecimal("45.00");
    private static final BigDecimal DIARIA_MOTO = new BigDecimal("25.00");

    @Override
    public TipoTarifa tipo() {
        return TipoTarifa.DIARIA;
    }

    @Override
    public BigDecimal calcular(Ticket ticket, LocalDateTime saida) {
        // conta por dia do calendário: entrou 23h e saiu 1h do dia seguinte = 2 diárias
        long dias = ChronoUnit.DAYS.between(
                ticket.getEntrada().toLocalDate(),
                saida.toLocalDate()) + 1;

        BigDecimal valorDiaria = ticket.getTipoVeiculo() == TipoVeiculo.CARRO
                ? DIARIA_CARRO
                : DIARIA_MOTO;

        return valorDiaria.multiply(BigDecimal.valueOf(Math.max(1, dias)));
    }
}