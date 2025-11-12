<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Свободные отправления</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
</head>
<body>

<header class="header">
    <div class="container">
        <a href="${pageContext.request.contextPath}/admin/dashboard" class="logo">
            <div class="logo-icon">L</div>
            <span>ITIS — Админ</span>
        </a>
    </div>
</header>

<main class="main-content">
    <div class="container">
        <div class="card">
            <h1 class="card-title">Свободные отправления</h1>

            <c:if test="${empty shipments}">
                <p>Нет доступных отправлений для назначения маршрута.</p>
            </c:if>

            <c:if test="${not empty shipments}">
                <div style="display: flex; flex-direction: column; gap: 1rem;">

                    <c:forEach var="s" items="${shipments}">
                        <div style="
                            border: 1px solid var(--color-border);
                            padding: 1.2rem;
                            border-radius: 12px;
                            background: var(--color-white);
                            box-shadow: var(--shadow);
                        ">

                            <h2 style="font-size: 1.2rem; margin-bottom: 0.5rem;">
                                Отправление #${s.id}
                            </h2>

                            <p><strong>Получатель:</strong> ${s.recipientName}</p>
                            <p><strong>Адрес:</strong> ${s.recipientAddress}</p>
                            <p><strong>Вес (кг):</strong> ${s.weightKg}</p>
                            <p><strong>Размеры:</strong> ${s.dimensionsCm}</p>
                            <p><strong>Создано:</strong> ${s.createdAt}</p>

                            <a href="${pageContext.request.contextPath}/admin/designShipments/assign?shipmentId=${s.id}"
                               class="btn btn-primary"
                               style="margin-top: 1rem;">
                                Назначить маршрут
                            </a>
                        </div>
                    </c:forEach>

                </div>
            </c:if>
        </div>

    </div>
</main>

<footer class="footer">
    <div class="container">
        &copy; 2025 ITIS_LOGISTICS — Панель администратора
    </div>
</footer>

</body>
</html>
