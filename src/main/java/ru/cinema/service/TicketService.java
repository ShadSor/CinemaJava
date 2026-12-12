package ru.cinema.service;

import ru.cinema.domain.entity.Ticket;

import java.util.List;
import java.util.UUID;

public interface TicketService {

    Ticket sellTicket(UUID screeningId, int row, int seat, String customerName, int customerAge);

    void refundTicket(UUID ticketId);

    List<Ticket> getAllTickets();

    List<Ticket> getTicketsOfScreening(UUID screeningId);

    List<Ticket> searchTicketsByCustomer(String name);
}
