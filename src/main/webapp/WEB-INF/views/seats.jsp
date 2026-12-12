<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp"/>

<h1><c:out value="${screening.movie.title}"/></h1>
<p class="ticket-info">
    ${fmt.dateTime(screening.startTime)} · зал «<c:out value="${screening.hall.name}"/>» ·
    ${fmt.money(screening.price)}
</p>

<div class="seat-map">
    <c:forEach begin="1" end="${seatMap.rows}" var="row">
        <div class="seat-row">
            <span class="row-label">${row}</span>
            <c:forEach begin="1" end="${seatMap.seatsPerRow}" var="seat">
                <span class="seat ${seatMap.isTaken(row, seat) ? 'taken' : 'free'}">${seat}</span>
            </c:forEach>
        </div>
    </c:forEach>
</div>
<p class="legend">Серые места заняты, синие свободны.</p>

<h2>Продать билет</h2>
<form class="form" method="post" action="${pageContext.request.contextPath}/screenings/seats">
    <input type="hidden" name="screeningId" value="${screening.id}">
    <label>
        <span>Ряд</span>
        <input type="number" name="row" min="1" max="${screening.hall.rows}" required>
    </label>
    <label>
        <span>Место</span>
        <input type="number" name="seat" min="1" max="${screening.hall.seatsPerRow}" required>
    </label>
    <label>
        <span>Имя покупателя</span>
        <input type="text" name="customer" maxlength="255" required>
    </label>
    <label>
        <span>Возраст покупателя</span>
        <input type="number" name="age" min="0" max="120" required>
    </label>
    <div class="buttons">
        <button type="submit">Продать</button>
        <a class="button" href="${pageContext.request.contextPath}/screenings">Назад</a>
    </div>
</form>

<c:if test="${not empty tickets}">
    <h2>Проданные билеты</h2>
    <table>
        <thead>
        <tr>
            <th>Ряд</th>
            <th>Место</th>
            <th>Покупатель</th>
            <th>Цена</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${tickets}" var="ticket">
            <tr>
                <td>${ticket.row}</td>
                <td>${ticket.seat}</td>
                <td><c:out value="${ticket.customerName}"/></td>
                <td>${fmt.money(ticket.price)}</td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</c:if>

<jsp:include page="footer.jsp"/>
