package com.example.parkease.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.parkease.domain.StatusTicket;
import com.example.parkease.domain.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findFirstByPlacaAndStatusOrderByEntradaDesc(String placa, StatusTicket status);

    List<Ticket> findByStatusOrderByEntradaAsc(StatusTicket status);

    List<Ticket> findAllByOrderByEntradaDesc();
}