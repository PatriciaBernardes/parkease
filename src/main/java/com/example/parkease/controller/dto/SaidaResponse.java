package com.example.parkease.controller.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.parkease.domain.TipoTarifa;

public record SaidaResponse(String placa,
                            String vaga,
                            TipoTarifa tipoTarifa,
                            LocalDateTime entrada,
                            LocalDateTime saida,
                            BigDecimal valor,
                            String mensagem) {
}