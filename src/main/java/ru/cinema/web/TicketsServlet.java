package ru.cinema.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.cinema.domain.entity.Ticket;
import ru.cinema.service.TicketService;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class TicketsServlet extends BaseServlet {

    private final TicketService ticketService;

    public TicketsServlet(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        final String query = request.getParameter("q");
        final List<Ticket> tickets = query == null || query.isBlank()
                ? ticketService.getAllTickets()
                : ticketService.searchTicketsByCustomer(query);
        request.setAttribute("tickets", tickets);
        request.setAttribute("query", query == null ? "" : query);
        request.setAttribute("title", "Билеты");
        render(request, response, "tickets");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if ("refund".equals(request.getParameter("action"))) {
                ticketService.refundTicket(UUID.fromString(request.getParameter("id")));
            }
            redirect(response, request.getContextPath() + "/tickets");
        } catch (RuntimeException e) {
            fail(response, request.getContextPath() + "/tickets", e);
        }
    }
}
