package com.example.parkease.pattern.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ReceitaListener {

    private static final Logger log = LoggerFactory.getLogger(ReceitaListener.class);

    @EventListener
    public void registrarReceita(TicketFechadoEvent evento) {
        log.info("[FINANCEIRO] Receita registrada: placa {} | vaga {} | R$ {}",
                evento.placa(), evento.vaga(), evento.valor());
    }
}