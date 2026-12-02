package com.example.parkease.pattern.chain;

import org.springframework.stereotype.Component;

import com.example.parkease.domain.StatusTicket;
import com.example.parkease.exception.RegraNegocioException;
import com.example.parkease.repository.TicketRepository;

@Component
public class ValidadorVeiculoNoPatio extends ValidadorEntrada {

    private final TicketRepository ticketRepository;

    public ValidadorVeiculoNoPatio(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Override
    protected void executar(PedidoEntrada pedido) {
        String placa = pedido.placa().trim().toUpperCase();

        boolean jaEstaNoPatio = ticketRepository
                .findFirstByPlacaAndStatusOrderByEntradaDesc(placa, StatusTicket.ABERTO)
                .isPresent();

        if (jaEstaNoPatio) {
            throw new RegraNegocioException("O veículo " + placa + " já está no pátio.");
        }
    }
}