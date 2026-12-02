package com.example.parkease.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.parkease.domain.StatusTicket;
import com.example.parkease.domain.Ticket;
import com.example.parkease.domain.TipoTarifa;
import com.example.parkease.domain.Vaga;
import com.example.parkease.exception.EntidadeNaoEncontradaException;
import com.example.parkease.exception.RegraNegocioException;
import com.example.parkease.pattern.chain.PedidoEntrada;
import com.example.parkease.pattern.chain.ValidadorEntrada;
import com.example.parkease.pattern.observer.TicketFechadoEvent;
import com.example.parkease.pattern.strategy.TarifaStrategyFactory;
import com.example.parkease.repository.TicketRepository;
import com.example.parkease.repository.VagaRepository;

@Service
public class EstacionamentoFacade {

    private final ValidadorEntrada cadeiaValidacao;
    private final VagaRepository vagaRepository;
    private final TicketRepository ticketRepository;
    private final TarifaStrategyFactory tarifaFactory;
    private final ApplicationEventPublisher publisher;

    public EstacionamentoFacade(ValidadorEntrada cadeiaValidacao,
                                VagaRepository vagaRepository,
                                TicketRepository ticketRepository,
                                TarifaStrategyFactory tarifaFactory,
                                ApplicationEventPublisher publisher) {
        this.cadeiaValidacao = cadeiaValidacao;
        this.vagaRepository = vagaRepository;
        this.ticketRepository = ticketRepository;
        this.tarifaFactory = tarifaFactory;
        this.publisher = publisher;
    }

    @Transactional
    public Ticket registrarEntrada(PedidoEntrada pedido) {
        // 1. Chain of Responsibility: valida tudo antes de mexer no pátio
        cadeiaValidacao.validar(pedido);

        // 2. Reserva a primeira vaga livre compatível com o tipo de veículo
        Vaga vaga = vagaRepository
                .findFirstByTipoVeiculoAndOcupadaFalseOrderByCodigoAsc(pedido.tipoVeiculo())
                .orElseThrow(() -> new RegraNegocioException("Não há vaga livre"));
        vaga.ocupar();

        // 3. Builder monta o ticket já com status ABERTO e placa normalizada
        Ticket ticket = Ticket.builder()
                .placa(pedido.placa())
                .tipoVeiculo(pedido.tipoVeiculo())
                .tipoTarifa(pedido.tipoTarifa() == null ? TipoTarifa.HORA : pedido.tipoTarifa())
                .vaga(vaga.getCodigo())
                .entrada(LocalDateTime.now())
                .build();

        return ticketRepository.save(ticket);
    }

    @Transactional
    public Ticket registrarSaida(String placa) {
        String placaNormalizada = placa.trim().toUpperCase();

        Ticket ticket = ticketRepository
                .findFirstByPlacaAndStatusOrderByEntradaDesc(placaNormalizada, StatusTicket.ABERTO)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                        "Nenhum ticket aberto para a placa " + placaNormalizada));

        LocalDateTime saida = LocalDateTime.now();

        // 4. Strategy: a tarifa correta é escolhida pela factory, sem if/else aqui
        BigDecimal valor = tarifaFactory.obter(ticket.getTipoTarifa()).calcular(ticket, saida);

        ticket.fechar(saida, valor);

        // 5. Libera a vaga (o JPA grava o UPDATE sozinho ao fim da transação)
        vagaRepository.findByCodigo(ticket.getVaga()).ifPresent(Vaga::liberar);

        // 6. Observer: publica o fato, os listeners reagem sem que eu os conheça
        publisher.publishEvent(new TicketFechadoEvent(
                ticket.getPlaca(),
                ticket.getVaga(),
                valor,
                ticket.getEntrada(),
                ticket.getSaida()));

        return ticket;
    }

    @Transactional(readOnly = true)
    public List<Ticket> listarPatio() {
        return ticketRepository.findByStatusOrderByEntradaAsc(StatusTicket.ABERTO);
    }

    @Transactional(readOnly = true)
    public List<Ticket> listarTodos() {
        return ticketRepository.findAllByOrderByEntradaDesc();
    }
}