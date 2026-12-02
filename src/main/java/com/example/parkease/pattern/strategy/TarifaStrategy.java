package com.example.parkease.pattern.strategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.parkease.domain.Ticket;
import com.example.parkease.domain.TipoTarifa;

public interface TarifaStrategy {

    TipoTarifa tipo();

    BigDecimal calcular(Ticket ticket, LocalDateTime saida);
}