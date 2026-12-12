package ru.cinema.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.cinema.service.HallService;

import java.io.IOException;

public class HallFormServlet extends BaseServlet {

    private final HallService hallService;

    public HallFormServlet(HallService hallService) {
        this.hallService = hallService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("title", "Новый зал");
        render(request, response, "hall-form");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            final String name = request.getParameter("name");
            final int rows = Integer.parseInt(request.getParameter("rows"));
            final int seatsPerRow = Integer.parseInt(request.getParameter("seatsPerRow"));
            hallService.addHall(name, rows, seatsPerRow);
            redirect(response, request.getContextPath() + "/halls");
        } catch (RuntimeException e) {
            fail(response, request.getContextPath() + "/halls/new", e);
        }
    }
}
