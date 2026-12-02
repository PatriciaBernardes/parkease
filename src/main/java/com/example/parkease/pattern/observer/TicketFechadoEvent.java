package com.example.parkease.pattern.observer;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TicketFechadoEvent(String placa,
                                String vaga,
                                BigDecimal valor,
                                LocalDateTime entrada,
                                LocalDateTime saida) {
}