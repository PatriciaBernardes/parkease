package com.example.parkease.pattern.chain;

import com.example.parkease.domain.TipoTarifa;
import com.example.parkease.domain.TipoVeiculo;

//record é um atalho do Java moderno: gera construtor, getters (com nome placa()), equals, hashCode e toString automaticamente, e o objeto é imutável.
public record PedidoEntrada(String placa, TipoVeiculo tipoVeiculo, TipoTarifa tipoTarifa) {
}