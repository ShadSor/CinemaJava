package ru.cinema.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.cinema.domain.entity.Screening;
import ru.cinema.domain.entity.Ticket;
import ru.cinema.service.ScreeningService;
import ru.cinema.service.TicketService;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class SeatsServlet extends BaseServlet {

    private final ScreeningService screeningService;
    private final TicketService ticketService;

    public SeatsServlet(ScreeningService screeningService, TicketService ticketService) {
        this.screeningService = screeningService;
        this.ticketService = ticketService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            final UUID screeningId = uuidParam(request, "id");
            final Screening screening = screeningService.getScreening(screeningId);
            final List<Ticket> tickets = ticketService.getTicketsOfScreening(screeningId);
            request.setAttribute("screening", screening);
            request.setAttribute("tickets", tickets);
            request.setAttribute("seatMap", new SeatMap(screening.getHall(), tickets));
            request.setAttribute("title", "Места на сеансе");
            render(request, response, "seats");
        } catch (RuntimeException e) {
            fail(response, request.getContextPath() + "/screenings", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        final String screeningIdParam = request.getParameter("screeningId");
        try {
            final UUID screeningId = uuidParam(request, "screeningId");
            final int row = intParam(request, "row");
            final int seat = intParam(request, "seat");
            final String customer = request.getParameter("customer");
            final int age = intParam(request, "age");
            ticketService.sellTicket(screeningId, row, seat, customer, age);
            redirect(response, request.getContextPath() + "/screenings/seats?id=" + screeningId);
        } catch (RuntimeException e) {
            fail(response, request.getContextPath() + "/screenings/seats?id=" + screeningIdParam, e);
        }
    }
}
