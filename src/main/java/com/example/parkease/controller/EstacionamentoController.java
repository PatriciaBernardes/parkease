package com.example.parkease.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.parkease.controller.dto.EntradaRequest;
import com.example.parkease.controller.dto.SaidaResponse;
import com.example.parkease.controller.dto.TicketResponse;
import com.example.parkease.domain.Ticket;
import com.example.parkease.pattern.chain.PedidoEntrada;
import com.example.parkease.service.EstacionamentoFacade;

@RestController
@RequestMapping("/api/estacionamento")
public class EstacionamentoController {

    private final EstacionamentoFacade facade;

    public EstacionamentoController(EstacionamentoFacade facade) {
        this.facade = facade;
    }

    @PostMapping("/entrada")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse entrada(@RequestBody @Valid EntradaRequest request) {
        Ticket ticket = facade.registrarEntrada(
                new PedidoEntrada(request.placa(), request.tipoVeiculo(), request.tipoTarifa()));
        return TicketResponse.de(ticket);
    }

    @PostMapping("/saida/{placa}")
    public SaidaResponse saida(@PathVariable String placa) {
        Ticket ticket = facade.registrarSaida(placa);
        return new SaidaResponse(
                ticket.getPlaca(),
                ticket.getVaga(),
                ticket.getTipoTarifa(),
                ticket.getEntrada(),
                ticket.getSaida(),
                ticket.getValor(),
                "Estadia encerrada. Vaga " + ticket.getVaga() + " liberada.");
    }

    @GetMapping("/patio")
    public List<TicketResponse> patio() {
        return facade.listarPatio().stream().map(TicketResponse::de).toList();
    }

    @GetMapping("/tickets")
    public List<TicketResponse> tickets() {
        return facade.listarTodos().stream().map(TicketResponse::de).toList();
    }
}