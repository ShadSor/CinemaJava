package ru.cinema.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.cinema.service.HallService;
import ru.cinema.service.MovieService;
import ru.cinema.service.ScreeningService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class ScreeningFormServlet extends BaseServlet {

    private final MovieService movieService;
    private final HallService hallService;
    private final ScreeningService screeningService;

    public ScreeningFormServlet(MovieService movieService, HallService hallService, ScreeningService screeningService) {
        this.movieService = movieService;
        this.hallService = hallService;
        this.screeningService = screeningService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("movies", movieService.getAllMovies());
        request.setAttribute("halls", hallService.getAllHalls());
        request.setAttribute("title", "Новый сеанс");
        render(request, response, "screening-form");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            final UUID movieId = UUID.fromString(request.getParameter("movieId"));
            final UUID hallId = UUID.fromString(request.getParameter("hallId"));
            final LocalDateTime startTime = LocalDateTime.parse(request.getParameter("startTime"));
            final BigDecimal price = new BigDecimal(request.getParameter("price").replace(',', '.'));
            screeningService.scheduleScreening(movieId, hallId, startTime, price);
            redirect(response, request.getContextPath() + "/screenings");
        } catch (RuntimeException e) {
            fail(response, request.getContextPath() + "/screenings/new", e);
        }
    }
}
