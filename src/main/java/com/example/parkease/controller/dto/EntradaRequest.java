package com.example.parkease.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.example.parkease.domain.TipoTarifa;
import com.example.parkease.domain.TipoVeiculo;

public record EntradaRequest(
        @NotBlank(message = "a placa é obrigatória") String placa,
        @NotNull(message = "o tipo de veículo é obrigatório") TipoVeiculo tipoVeiculo,
        TipoTarifa tipoTarifa) {
}