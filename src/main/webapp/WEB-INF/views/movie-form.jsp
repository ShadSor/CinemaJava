<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="header.jsp"/>

<h1>Новый фильм</h1>

<form class="form" method="post" action="${pageContext.request.contextPath}/movies/new">
    <label>
        <span>Название</span>
        <input type="text" name="title" maxlength="255" required>
    </label>
    <label>
        <span>Жанр</span>
        <input type="text" name="genre" maxlength="100" required>
    </label>
    <label>
        <span>Длительность, минут</span>
        <input type="number" name="duration" min="1" value="120" required>
    </label>
    <label>
        <span>Возрастное ограничение</span>
        <input type="number" name="ageLimit" min="0" max="21" value="12" required>
    </label>
    <div class="buttons">
        <button type="submit">Добавить</button>
        <a class="button" href="${pageContext.request.contextPath}/movies">Отмена</a>
    </div>
</form>

<jsp:include page="footer.jsp"/>
