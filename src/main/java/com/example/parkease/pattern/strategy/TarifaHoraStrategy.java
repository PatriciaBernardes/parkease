package com.example.parkease.pattern.strategy;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.example.parkease.domain.Ticket;
import com.example.parkease.domain.TipoTarifa;
import com.example.parkease.domain.TipoVeiculo;

@Component
public class TarifaHoraStrategy implements TarifaStrategy {

    private static final BigDecimal HORA_CARRO = new BigDecimal("10.00");
    private static final BigDecimal HORA_MOTO = new BigDecimal("5.00");

    @Override
    public TipoTarifa tipo() {
        return TipoTarifa.HORA;
    }

    @Override
    public BigDecimal calcular(Ticket ticket, LocalDateTime saida) {
        long minutos = Duration.between(ticket.getEntrada(), saida).toMinutes();

        // hora iniciada conta como hora cheia: 61 minutos = 2 horas
        long horas = Math.max(1, (long) Math.ceil(minutos / 60.0));

        BigDecimal valorHora = ticket.getTipoVeiculo() == TipoVeiculo.CARRO
                ? HORA_CARRO
                : HORA_MOTO;

        return valorHora.multiply(BigDecimal.valueOf(horas));
    }
}