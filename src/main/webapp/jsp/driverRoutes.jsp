<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Мои маршруты</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
</head>
<body>

<header class="header">
    <div class="container">
        <a href="${pageContext.request.contextPath}/users/userProfile" class="logo">
            <div class="logo-icon">L</div>
            <span>ITIS</span>
        </a>
    </div>
</header>

<main class="main-content">
    <div class="container">
        <div class="card">
            <h1 class="card-title">Мои маршруты</h1>

            <c:if test="${empty driverRoutes}">
                <p>У вас пока нет назначенных маршрутов.</p>
                <div style="margin-top: 1.5rem;">
                    <a href="${pageContext.request.contextPath}/users/userProfile" class="btn btn-secondary">
                        Назад в профиль
                    </a>
                </div>
            </c:if>

            <c:if test="${not empty driverRoutes}">
                <table style="width:100%; border-collapse: collapse;">
                    <thead>
                    <tr style="border-bottom: 2px solid var(--color-border); text-align: left;">
                        <th style="padding: 0.75rem;">ID</th>
                        <th style="padding: 0.75rem;">Откуда</th>
                        <th style="padding: 0.75rem;">Куда</th>
                        <th style="padding: 0.75rem;">План. дата</th>
                        <th style="padding: 0.75rem;">Статус</th>
                        <th style="padding: 0.75rem;">Действие</th>
                    </tr>
                    </thead>

                    <tbody>
                    <c:forEach var="route" items="${driverRoutes}">
                        <tr style="border-bottom: 1px solid var(--color-border);">
                            <td style="padding: 0.75rem;">#${route.id}</td>
                            <td style="padding: 0.75rem;">${route.departureLocation}</td>
                            <td style="padding: 0.75rem;">${route.destinationLocation}</td>
                            <td style="padding: 0.75rem;">${route.plannedDepartureTime}</td>

                            <td style="padding: 0.75rem;">
                                <c:choose>
                                    <c:when test="${route.status == 'PLANNED'}">⏳ Запланирован</c:when>
                                    <c:when test="${route.status == 'ACTIVE'}">✅ В пути</c:when>
                                    <c:when test="${route.status == 'COMPLETED'}">✔ Доставлено</c:when>
                                    <c:otherwise>❌ Отменён</c:otherwise>
                                </c:choose>
                            </td>
                        <c:if test="${route.status == 'ACTIVE'}">
                            <td style="padding: 0.75rem;">
                                <a href="${pageContext.request.contextPath}/users/driver/routes/route/accept?routeId=${route.id}"
                                   class="btn btn-primary" style="padding: 0.4rem 1rem; font-size: 0.9rem;">
                                    Подробнее
                                </a>
                            </td>
                        </tr>
                        </c:if>
                    </c:forEach>
                    </tbody>
                </table>

                <div style="margin-top: 2rem;">
                    <a href="${pageContext.request.contextPath}/users/userProfile" class="btn btn-secondary">
                        Назад в профиль
                    </a>
                </div>
            </c:if>

        </div>
    </div>
</main>

<footer class="footer">
    <div class="container">
        &copy; 2025 ITIS_LOGISTICS — Логистическая система
    </div>
</footer>

</body>
</html>
