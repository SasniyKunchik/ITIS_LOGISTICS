<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Профиль администратора</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
</head>
<body>


<header class="header">
    <div class="container ">
        <a href="${pageContext.request.contextPath}/admin/dashboard" class="logo">
            <div class="logo-icon">L</div>
            <span>ITIS ADMIN</span>
        </a>
        <br>
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary"
           style="margin-left:auto;">
            Выйти
        </a>
    </div>
</header>


<main class="main-content">
    <div class="container">
        <div class="card">
            <h1 class="card-title">Профиль администратора</h1>

            <div class="profile-info">
                <div class="profile-item">
                    <span class="profile-label">Email</span>
                    <span class="profile-value">${sessionScope.email}</span>
                </div>

                <div class="profile-item">
                    <span class="profile-label">Полное имя</span>
                    <span class="profile-value">${sessionScope.fullName}</span>
                </div>

                <div class="profile-item">
                    <span class="profile-label">Роль</span>
                    <span class="profile-value">Администратор</span>
                </div>

                <div class="profile-item">
                    <span class="profile-label">ID</span>
                    <span class="profile-value">#${sessionScope.userId}</span>
                </div>
            </div>

            <div style="margin-top: 2rem;">
                <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-primary">Пользователи</a>
                <a href="${pageContext.request.contextPath}/admin/shipments" class="btn btn-primary" style="margin-left: 1rem;">Заказы</a>
                <a href="${pageContext.request.contextPath}/admin/routes" class="btn btn-primary" style="margin-left: 1rem;">Маршруты</a>
                <a href="${pageContext.request.contextPath}/admin/designShipments" class="btn btn-primary" style="margin-left: 1rem;">распределение отправок</a>
            </div>

        </div>
    </div>
</main>


<footer class="footer">
    <div class="container">
        &copy; 2025 ITIS_LOGISTICS — Административная панель
    </div>
</footer>

</body>
</html>
