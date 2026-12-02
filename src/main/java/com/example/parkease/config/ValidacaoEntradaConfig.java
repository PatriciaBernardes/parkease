package com.example.parkease.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.example.parkease.pattern.chain.ValidadorEntrada;
import com.example.parkease.pattern.chain.ValidadorPlaca;
import com.example.parkease.pattern.chain.ValidadorVagaLivre;
import com.example.parkease.pattern.chain.ValidadorVeiculoNoPatio;

@Configuration
public class ValidacaoEntradaConfig {

    @Bean
    @Primary //Quando houver dúvida sobre qual bean injetar, o Spring vai priorizar este.
    public ValidadorEntrada cadeiaValidacaoEntrada(ValidadorPlaca placa,
                                                ValidadorVagaLivre vaga,
                                                ValidadorVeiculoNoPatio duplicado) {
        placa.definirProximo(vaga).definirProximo(duplicado);
        return placa; // devolve o primeiro elo; o resto está encadeado
    }
}