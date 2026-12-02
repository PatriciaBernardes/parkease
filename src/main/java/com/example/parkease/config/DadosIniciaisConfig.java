package com.example.parkease.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.parkease.domain.TipoVeiculo;
import com.example.parkease.domain.Vaga;
import com.example.parkease.repository.VagaRepository;

@Configuration
public class DadosIniciaisConfig {

    @Bean
    public CommandLineRunner carregarVagas(VagaRepository vagaRepository) {
        return args -> vagaRepository.saveAll(List.of(
                new Vaga("A1", TipoVeiculo.CARRO),
                new Vaga("A2", TipoVeiculo.CARRO),
                new Vaga("A3", TipoVeiculo.CARRO),
                new Vaga("M1", TipoVeiculo.MOTO),
                new Vaga("M2", TipoVeiculo.MOTO)));
    }
}