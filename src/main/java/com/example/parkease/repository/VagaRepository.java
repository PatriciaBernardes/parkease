package com.example.parkease.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.parkease.domain.TipoVeiculo;
import com.example.parkease.domain.Vaga;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    Optional<Vaga> findFirstByTipoVeiculoAndOcupadaFalseOrderByCodigoAsc(TipoVeiculo tipoVeiculo);

    Optional<Vaga> findByCodigo(String codigo);
}