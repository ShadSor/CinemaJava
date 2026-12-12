package ru.cinema.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.cinema.service.MovieService;

import java.io.IOException;

public class MovieFormServlet extends BaseServlet {

    private final MovieService movieService;

    public MovieFormServlet(MovieService movieService) {
        this.movieService = movieService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("title", "Новый фильм");
        render(request, response, "movie-form");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            final String title = request.getParameter("title");
            final String genre = request.getParameter("genre");
            final int duration = Integer.parseInt(request.getParameter("duration"));
            final int ageLimit = Integer.parseInt(request.getParameter("ageLimit"));
            movieService.addMovie(title, duration, genre, ageLimit);
            redirect(response, request.getContextPath() + "/movies");
        } catch (RuntimeException e) {
            fail(response, request.getContextPath() + "/movies/new", e);
        }
    }
}
