<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp"/>

<h1>Новый зал</h1>

<form class="form" method="post" action="${pageContext.request.contextPath}/halls/new">
    <label>
        <span>Название</span>
        <input type="text" name="name" maxlength="100" required>
    </label>
    <label>
        <span>Количество рядов</span>
        <input type="number" name="rows" min="1" value="6" required>
    </label>
    <label>
        <span>Мест в ряду</span>
        <input type="number" name="seatsPerRow" min="1" value="10" required>
    </label>
    <div class="buttons">
        <button type="submit">Добавить</button>
        <a class="button" href="${pageContext.request.contextPath}/halls">Отмена</a>
    </div>
</form>

<jsp:include page="footer.jsp"/>
