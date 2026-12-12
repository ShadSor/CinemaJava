package ru.cinema.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.cinema.domain.exception.ValidationException;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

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

    protected UUID uuidParam(HttpServletRequest request, String name) {
        final String value = request.getParameter(name);
        try {
            return UUID.fromString(value);
        } catch (RuntimeException e) {
            throw new ValidationException("Некорректный идентификатор");
        }
    }

    protected int intParam(HttpServletRequest request, String name) {
        final String value = request.getParameter(name);
        try {
            return Integer.parseInt(value.trim());
        } catch (RuntimeException e) {
            throw new ValidationException("Поле должно быть числом");
        }
    }

    protected BigDecimal decimalParam(HttpServletRequest request, String name) {
        final String value = request.getParameter(name);
        try {
            return new BigDecimal(value.trim().replace(',', '.'));
        } catch (RuntimeException e) {
            throw new ValidationException("Поле должно быть числом");
        }
    }

    protected LocalDateTime dateTimeParam(HttpServletRequest request, String name) {
        final String value = request.getParameter(name);
        try {
            return LocalDateTime.parse(value);
        } catch (RuntimeException e) {
            throw new ValidationException("Укажите дату и время");
        }
    }
}
