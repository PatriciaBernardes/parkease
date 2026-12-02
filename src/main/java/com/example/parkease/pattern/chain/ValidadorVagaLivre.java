package com.example.parkease.pattern.chain;

import org.springframework.stereotype.Component;

import com.example.parkease.exception.RegraNegocioException;
import com.example.parkease.repository.VagaRepository;

@Component
public class ValidadorVagaLivre extends ValidadorEntrada {

    private final VagaRepository vagaRepository;

    public ValidadorVagaLivre(VagaRepository vagaRepository) {
        this.vagaRepository = vagaRepository;
    }

    @Override
    protected void executar(PedidoEntrada pedido) {
        boolean temVaga = vagaRepository
                .findFirstByTipoVeiculoAndOcupadaFalseOrderByCodigoAsc(pedido.tipoVeiculo())
                .isPresent();

        if (!temVaga) {
            throw new RegraNegocioException("Não há vaga livre para " + pedido.tipoVeiculo());
        }
    }
}