package ru.cinema.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.cinema.domain.entity.Screening;
import ru.cinema.service.ScreeningService;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class ScreeningsServlet extends BaseServlet {

    private final ScreeningService screeningService;

    public ScreeningsServlet(ScreeningService screeningService) {
        this.screeningService = screeningService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        final List<Screening> screenings = screeningService.getAllScreenings();
        request.setAttribute("screenings", screenings);
        request.setAttribute("title", "Сеансы");
        render(request, response, "screenings");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if ("cancel".equals(request.getParameter("action"))) {
                screeningService.cancelScreening(UUID.fromString(request.getParameter("id")));
            }
            redirect(response, request.getContextPath() + "/screenings");
        } catch (RuntimeException e) {
            fail(response, request.getContextPath() + "/screenings", e);
        }
    }
}
