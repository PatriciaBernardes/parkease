package com.example.parkease.pattern.strategy;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.example.parkease.domain.TipoTarifa;
import com.example.parkease.exception.RegraNegocioException;

@Component
public class TarifaStrategyFactory {

    private final Map<TipoTarifa, TarifaStrategy> estrategias = new EnumMap<>(TipoTarifa.class);

    public TarifaStrategyFactory(List<TarifaStrategy> lista) {
        lista.forEach(estrategia -> estrategias.put(estrategia.tipo(), estrategia));
    }

    public TarifaStrategy obter(TipoTarifa tipo) {
        TarifaStrategy estrategia = estrategias.get(tipo);
        if (estrategia == null) {
            throw new RegraNegocioException("Tarifa não suportada: " + tipo);
        }
        return estrategia;
    }
}