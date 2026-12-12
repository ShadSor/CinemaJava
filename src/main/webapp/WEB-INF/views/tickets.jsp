<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="header.jsp"/>

<h1>Билеты</h1>

<form class="search" method="get" action="${pageContext.request.contextPath}/tickets">
    <input type="text" name="q" value="${fn:escapeXml(query)}" placeholder="Поиск по имени покупателя">
    <button type="submit">Найти</button>
    <c:if test="${not empty query}">
        <a class="button" href="${pageContext.request.contextPath}/tickets">Сбросить</a>
    </c:if>
</form>

<c:choose>
    <c:when test="${empty tickets}">
        <p class="muted">Билетов нет.</p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
            <tr>
                <th>Фильм</th>
                <th>Начало</th>
                <th>Ряд</th>
                <th>Место</th>
                <th>Покупатель</th>
                <th>Цена</th>
                <th></th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${tickets}" var="ticket">
                <tr>
                    <td><c:out value="${ticket.screening.movie.title}"/></td>
                    <td>${fmt.dateTime(ticket.screening.startTime)}</td>
                    <td>${ticket.row}</td>
                    <td>${ticket.seat}</td>
                    <td><c:out value="${ticket.customerName}"/></td>
                    <td>${fmt.money(ticket.price)}</td>
                    <td class="actions">
                        <form method="post" action="${pageContext.request.contextPath}/tickets">
                            <input type="hidden" name="action" value="refund">
                            <input type="hidden" name="id" value="${ticket.id}">
                            <button class="danger" type="submit">Вернуть</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<jsp:include page="footer.jsp"/>
