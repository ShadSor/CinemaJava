<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp"/>

<h1>Новый сеанс</h1>

<c:choose>
    <c:when test="${empty movies or empty halls}">
        <p class="muted">Сначала добавьте хотя бы один фильм и один зал.</p>
        <p>
            <a class="button" href="${pageContext.request.contextPath}/movies/new">Добавить фильм</a>
            <a class="button" href="${pageContext.request.contextPath}/halls/new">Добавить зал</a>
        </p>
    </c:when>
    <c:otherwise>
        <form class="form" method="post" action="${pageContext.request.contextPath}/screenings/new">
            <label>
                <span>Фильм</span>
                <select name="movieId" required>
                    <c:forEach items="${movies}" var="movie">
                        <option value="${movie.id}"><c:out value="${movie.title}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                <span>Зал</span>
                <select name="hallId" required>
                    <c:forEach items="${halls}" var="hall">
                        <option value="${hall.id}"><c:out value="${hall.name}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                <span>Начало</span>
                <input type="datetime-local" name="startTime" required>
            </label>
            <label>
                <span>Цена билета</span>
                <input type="number" name="price" min="0" step="0.01" value="400" required>
            </label>
            <div class="buttons">
                <button type="submit">Назначить</button>
                <a class="button" href="${pageContext.request.contextPath}/screenings">Отмена</a>
            </div>
        </form>
    </c:otherwise>
</c:choose>

<jsp:include page="footer.jsp"/>
