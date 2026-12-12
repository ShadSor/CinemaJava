<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="header.jsp"/>

<div class="page-head">
    <h1>Фильмы</h1>
    <a class="button" href="${pageContext.request.contextPath}/movies/new">Добавить фильм</a>
</div>

<form class="search" method="get" action="${pageContext.request.contextPath}/movies">
    <input type="text" name="q" value="${fn:escapeXml(query)}" placeholder="Поиск по названию">
    <button type="submit">Найти</button>
    <c:if test="${not empty query}">
        <a class="button" href="${pageContext.request.contextPath}/movies">Сбросить</a>
    </c:if>
</form>

<c:choose>
    <c:when test="${empty movies}">
        <p class="muted">Фильмов пока нет.</p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
            <tr>
                <th>Название</th>
                <th>Жанр</th>
                <th>Длительность</th>
                <th>Возраст</th>
                <th></th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${movies}" var="movie">
                <tr>
                    <td><c:out value="${movie.title}"/></td>
                    <td><c:out value="${movie.genre}"/></td>
                    <td>${movie.durationMinutes} мин</td>
                    <td>${movie.ageLimit}+</td>
                    <td class="actions">
                        <form method="post" action="${pageContext.request.contextPath}/movies">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${movie.id}">
                            <button class="danger" type="submit">Удалить</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<jsp:include page="footer.jsp"/>
