package ru.cinema.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public abstract class BaseServlet extends HttpServlet {

    protected void render(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        request.setAttribute("fmt", ViewFormat.INSTANCE);
        request.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(request, response);
    }

    protected void redirect(HttpServletResponse response, String url) throws IOException {
        response.sendRedirect(url);
    }

    protected void fail(HttpServletResponse response, String url, RuntimeException error) throws IOException {
        final String message = error.getMessage() == null ? "Не удалось выполнить действие" : error.getMessage();
        final String separator = url.contains("?") ? "&" : "?";
        response.sendRedirect(url + separator + "error=" + URLEncoder.encode(message, StandardCharsets.UTF_8));
    }
}
