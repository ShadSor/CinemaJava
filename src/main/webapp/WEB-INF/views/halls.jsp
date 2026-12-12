<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp"/>

<div class="page-head">
    <h1>Залы</h1>
    <a class="button" href="${pageContext.request.contextPath}/halls/new">Добавить зал</a>
</div>

<c:choose>
    <c:when test="${empty halls}">
        <p class="muted">Залов пока нет.</p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
            <tr>
                <th>Название</th>
                <th>Рядов</th>
                <th>Мест в ряду</th>
                <th>Всего мест</th>
                <th></th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${halls}" var="hall">
                <tr>
                    <td><c:out value="${hall.name}"/></td>
                    <td>${hall.rows}</td>
                    <td>${hall.seatsPerRow}</td>
                    <td>${hall.capacity()}</td>
                    <td class="actions">
                        <form method="post" action="${pageContext.request.contextPath}/halls">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${hall.id}">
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
