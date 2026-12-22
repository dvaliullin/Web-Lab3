<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!DOCTYPE html>
        <html lang="ru">

        <head>
            <meta charset="UTF-8">
            <title>Лабораторная работа №3 — Проверка точки</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/style.css?v=2">
        </head>

        <body>
            <div class="container">
                <header class="header">
                    <h1>Лабораторная работа №3</h1>
                    <p>Студент: <strong>Валиуллин Даниил</strong> | Группа: <strong>P3231</strong> | Вариант:
                        <strong>83588680</strong></p>
                </header>

                <div class="main-grid">
                    <section class="card graph-card">
                        <h2>Координатная плоскость</h2>
                        <canvas id="areaCanvas" width="400" height="400"
                            data-context-path="${pageContext.request.contextPath}"></canvas>
                        <p class="hint">Выберите радиус R и кликните по графику для проверки точки.</p>
                    </section>

                    <section class="card form-card">
                        <h2>Параметры точки</h2>
                        <div id="errorBox" class="error-box hidden"></div>

                        <form id="pointForm" method="get" action="${pageContext.request.contextPath}/controller"
                            novalidate>
                            <div class="form-group">
                                <label>Координата X:</label>
                                <div class="checkbox-group">
                                    <c:forTokens items="-5,-4,-3,-2,-1,0,1,2,3" delims="," var="val">
                                        <label class="checkbox-label">
                                            <input type="checkbox" name="x" value="${val}"> ${val}
                                        </label>
                                    </c:forTokens>
                                </div>
                            </div>

                            <div class="form-group">
                                <label for="yInput">Координата Y (-3 ... 5):</label>
                                <input type="text" id="yInput" name="y" placeholder="Введите число от -3 до 5"
                                    autocomplete="off">
                            </div>

                            <div class="form-group">
                                <label>Радиус R:</label>
                                <div class="checkbox-group">
                                    <c:forTokens items="1,2,3,4,5" delims="," var="rVal">
                                        <label class="checkbox-label">
                                            <input type="radio" name="r" value="${rVal}"> ${rVal}
                                        </label>
                                    </c:forTokens>
                                </div>
                            </div>

                            <button type="submit" class="btn">Проверить точку</button>
                        </form>
                    </section>
                </div>

                <section class="card table-card">
                    <h2>История проверок</h2>
                    <c:choose>
                        <c:when test="${empty applicationScope.results}">
                            <p>Предыдущих проверок пока нет.</p>
                        </c:when>
                        <c:otherwise>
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
                                    <c:forEach var="res" items="${applicationScope.results}">
                                        <tr class="point-row" data-x="${res.formattedX}" data-y="${res.formattedY}"
                                            data-r="${res.formattedR}" data-hit="${res.hit}">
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
                            <div id="pagination" class="pagination"></div>
                        </c:otherwise>
                    </c:choose>
                </section>
            </div>

            <script src="${pageContext.request.contextPath}/scripts/script.js?v=4"></script>
        </body>

        </html>