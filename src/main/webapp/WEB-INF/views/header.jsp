<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="ru">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> — Кинотеатр</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="top">
    <a class="brand" href="${pageContext.request.contextPath}/">Кинотеатр</a>
    <nav>
        <a href="${pageContext.request.contextPath}/movies">Фильмы</a>
        <a href="${pageContext.request.contextPath}/halls">Залы</a>
        <a href="${pageContext.request.contextPath}/screenings">Сеансы</a>
        <a href="${pageContext.request.contextPath}/tickets">Билеты</a>
    </nav>
</header>
<main>
    <c:if test="${not empty param.error}">
        <p class="error"><c:out value="${param.error}"/></p>
    </c:if>
