<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Мой профиль</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
</head>
<body>

<header class="header">
    <div class="container header-container">
        <a href="${pageContext.request.contextPath}/users/userProfile" class="logo">
            <div class="logo-icon">L</div>
            <span>ITIS</span>
        </a>


        <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary"
           style="margin-left:auto;">
            Выйти
        </a>
    </div>
</header>

<main class="main-content">
    <div class="container">

        <div class="card">
            <h1 class="card-title">Мой профиль</h1>
            <div class="profile-info">
                <div class="profile-item">
                    <span class="profile-label">ФИО</span>
                    <span class="profile-value">${user.fullName}</span>
                </div>
                <div class="profile-item">
                    <span class="profile-label">Email</span>
                    <span class="profile-value">${user.email}</span>
                </div>
                <div class="profile-item">
                    <span class="profile-label">Телефон</span>
                    <span class="profile-value">
                        <c:choose>
                            <c:when test="${not empty user.phone}">${user.phone}</c:when>
                            <c:otherwise>Не указан</c:otherwise>
                        </c:choose>
                    </span>
                </div>
                <div class="profile-item">
                    <span class="profile-label">ID профиля</span>
                    <span class="profile-value">#${user.id}</span>
                </div>
            </div>

            <div style="margin-top: 2rem;">
                <a href="${pageContext.request.contextPath}/users/userProfile/edit" class="btn btn-primary">Редактировать профиль</a>
                <a href="${pageContext.request.contextPath}/users/user/documents" class="btn btn-primary" style="margin-left: 1rem;">Мои документы</a>
                <a href="${pageContext.request.contextPath}/users/user/changePassword" class="btn btn-primary" style="margin-left: 1rem;">Сменить пароль</a>
                <c:if test="${sessionScope.role.name() == 'BUSINESS_CLIENT'}">
                    <a href="${pageContext.request.contextPath}/users/client/shipments" class="btn btn-primary" style="margin-left: 1rem;">Мои отправки</a>
                </c:if>
                <c:if test="${sessionScope.role.name() == 'DRIVER'}">
                    <a href="${pageContext.request.contextPath}/users/driver/routes" class="btn btn-primary" style="margin-left: 1rem;">Мои маршруты</a>
                </c:if>
            </div>
        </div>

        <div class="card">
            <div class="card-header-flex">
                <h2 class="card-title">Уведомления</h2>

                <c:if test="${unreadCount > 0}">
                    <form method="post" action="${pageContext.request.contextPath}/users/userProfile">
                        <button type="submit" class="btn btn-primary btn-small">Отметить все как прочитанные</button>
                    </form>
                </c:if>
            </div>

            <c:if test="${empty notifications}">
                <p>У вас пока нет уведомлений.</p>
            </c:if>

            <c:if test="${not empty notifications}">
                <div class="notification-list">
                    <c:forEach var="notification" items="${notifications}">
                        <div class="notification-item ${!notification.isRead() ? 'unread' : ''}">
                            <p class="notification-message">${notification.message}</p>
                            <span class="notification-date">${notification.createdAt}</span>
                        </div>
                    </c:forEach>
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