package ru.cinema.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.cinema.domain.entity.Hall;
import ru.cinema.service.HallService;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class HallsServlet extends BaseServlet {

    private final HallService hallService;

    public HallsServlet(HallService hallService) {
        this.hallService = hallService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        final List<Hall> halls = hallService.getAllHalls();
        request.setAttribute("halls", halls);
        request.setAttribute("title", "Залы");
        render(request, response, "halls");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if ("delete".equals(request.getParameter("action"))) {
                hallService.deleteHall(UUID.fromString(request.getParameter("id")));
            }
            redirect(response, request.getContextPath() + "/halls");
        } catch (RuntimeException e) {
            fail(response, request.getContextPath() + "/halls", e);
        }
    }
}
