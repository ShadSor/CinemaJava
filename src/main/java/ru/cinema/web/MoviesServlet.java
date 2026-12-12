package ru.cinema.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.cinema.domain.entity.Movie;
import ru.cinema.service.MovieService;

import java.io.IOException;
import java.util.List;

public class MoviesServlet extends BaseServlet {

    private final MovieService movieService;

    public MoviesServlet(MovieService movieService) {
        this.movieService = movieService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        final String query = request.getParameter("q");
        final List<Movie> movies = query == null || query.isBlank()
                ? movieService.getAllMovies()
                : movieService.searchMovies(query);
        request.setAttribute("movies", movies);
        request.setAttribute("query", query == null ? "" : query);
        request.setAttribute("title", "Фильмы");
        render(request, response, "movies");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if ("delete".equals(request.getParameter("action"))) {
                movieService.deleteMovie(uuidParam(request, "id"));
            }
            redirect(response, request.getContextPath() + "/movies");
        } catch (RuntimeException e) {
            fail(response, request.getContextPath() + "/movies", e);
        }
    }
}
