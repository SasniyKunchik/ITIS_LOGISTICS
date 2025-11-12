<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Маршрут</title>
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
            <h1 class="card-title">Маршрут №${route.id}</h1>

            <div class="profile-info">

                <div class="profile-item">
                    <span class="profile-label">Откуда</span>
                    <span class="profile-value">${route.departureLocation}</span>
                </div>

                <div class="profile-item">
                    <span class="profile-label">Куда</span>
                    <span class="profile-value">${route.destinationLocation}</span>
                </div>

                <div class="profile-item">
                    <span class="profile-label">Плановое время отправления</span>
                    <span class="profile-value">${route.plannedDepartureTime}</span>
                </div>

                <div class="profile-item">
                    <span class="profile-label">Статус</span>
                    <span class="profile-value">
                        <c:choose>
                            <c:when test="${route.status == 'PLANNED'}">🟦 Планируется</c:when>
                            <c:when test="${route.status == 'ACTIVE'}">🟩 В пути</c:when>
                            <c:when test="${route.status == 'COMPLETED'}">✅ Завершен</c:when>
                            <c:when test="${route.status == 'CANCELLED'}">❌ Отменён</c:when>
                        </c:choose>
                    </span>
                </div>

            </div>

            <br>

            <form method="post" action="${pageContext.request.contextPath}/users/driver/routes/route/accept">

                <input type="hidden" name="routeId" value="${route.id}">
                <button type="submit" class="btn btn-secondary">✔ Завершить маршрут</button>

                <a href="${pageContext.request.contextPath}/users/driver/routes"
                   class="btn btn-secondary" style="margin-left:1rem;">
                    Назад
                </a>

            </form>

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
