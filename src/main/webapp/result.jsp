<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Результат проверки — Лабораторная работа №3</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/style.css">
</head>
<body>
<div class="container">
    <header class="header">
        <h1>Результат проверки попадания точки</h1>
    </header>

    <section class="card">
        <c:choose>
            <c:when test="${not empty errorMessage}">
                <div class="error-box">
                    <c:out value="${errorMessage}"/>
                </div>
            </c:when>
            <c:when test="${not empty currentResults}">
                <table class="results-table">
                    <thead>
                    <tr>
                        <th>X</th>
                        <th>Y</th>
                        <th>R</th>
                        <th>Результат</th>
                        <th>Время запроса</th>
                        <th>Время работы (нс)</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="res" items="${currentResults}">
                        <tr>
                            <td>${res.formattedX}</td>
                            <td>${res.formattedY}</td>
                            <td>${res.formattedR}</td>
                            <td class="${res.statusCssClass}">${res.statusText}</td>
                            <td>${res.timestamp}</td>
                            <td>${res.executionTimeNanos}</td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:when>
            <c:otherwise>
                <p>Нет данных для отображения. Перейдите к форме для выполнения проверки.</p>
            </c:otherwise>
        </c:choose>

        <div class="actions">
            <a class="btn" href="${pageContext.request.contextPath}/controller">Назад</a>
        </div>
    </section>
</div>
</body>
</html>