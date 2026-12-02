package com.example.parkease.pattern.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class NotificacaoListener {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoListener.class);

    @EventListener
    public void aoFecharTicket(TicketFechadoEvent evento) {
        log.info("[NOTIFICACAO] Aviso enviado ao cliente da placa {}: estadia encerrada, total R$ {}",
                evento.placa(), evento.valor());
    }
}