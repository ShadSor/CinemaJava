<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp"/>

<div class="page-head">
    <h1>Сеансы</h1>
    <a class="button" href="${pageContext.request.contextPath}/screenings/new">Назначить сеанс</a>
</div>

<c:choose>
    <c:when test="${empty screenings}">
        <p class="muted">Сеансов пока нет.</p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
            <tr>
                <th>Фильм</th>
                <th>Зал</th>
                <th>Начало</th>
                <th>Конец</th>
                <th>Цена</th>
                <th></th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${screenings}" var="screening">
                <tr>
                    <td><c:out value="${screening.movie.title}"/></td>
                    <td><c:out value="${screening.hall.name}"/></td>
                    <td>${fmt.dateTime(screening.startTime)}</td>
                    <td>${fmt.dateTime(screening.endTime)}</td>
                    <td>${fmt.money(screening.price)}</td>
                    <td class="actions">
                        <a class="button" href="${pageContext.request.contextPath}/screenings/seats?id=${screening.id}">Места</a>
                        <form method="post" action="${pageContext.request.contextPath}/screenings">
                            <input type="hidden" name="action" value="cancel">
                            <input type="hidden" name="id" value="${screening.id}">
                            <button class="danger" type="submit">Отменить</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<jsp:include page="footer.jsp"/>
