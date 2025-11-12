<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Назначение маршрута отправлению</title>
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
            <h1 class="card-title">Назначение маршрута отправлению #${shipmentId}</h1>

            <c:if test="${empty routes}">
                <p>Нет доступных маршрутов, которые можно назначить этому отправлению.</p>
                <a href="${pageContext.request.contextPath}/admin/designShipments" class="btn btn-secondary" style="margin-top: 1rem;">
                    Назад
                </a>
            </c:if>

            <c:if test="${not empty routes}">

                <div style="display: flex; flex-direction: column; gap: 1.5rem; margin-top: 1rem;">

                    <c:forEach var="r" items="${routes}" varStatus="loop">

                        <%-- подсветка первого маршрута --%>
                        <c:set var="isBest" value="${loop.index == 0}" />

                        <div style="
                                background: ${isBest ? '#e9ffe9' : 'var(--color-white)'};
                                border-radius: 12px;
                                padding: 1.5rem;
                                box-shadow: var(--shadow);
                                border: 2px solid ${isBest ? '#2ecc71' : 'var(--color-border)'};
                                ">

                            <div style="display:flex; justify-content:space-between; align-items:center;">
                                <h2 style="font-size: 1.3rem; margin-bottom: 0.5rem;">
                                    Маршрут #${r.id}
                                </h2>

                                <c:if test="${isBest}">
                                    <span style="
                                        background: #2ecc71;
                                        color: white;
                                        padding: 4px 10px;
                                        border-radius: 6px;
                                        font-size: 0.85rem;
                                        font-weight: 600;
                                    ">Рекомендуется</span>
                                </c:if>
                            </div>

                            <p><strong>Откуда:</strong> ${r.departureLocation}</p>
                            <p><strong>Куда:</strong> ${r.destinationLocation}</p>
                            <p><strong>Планируемое время отправления:</strong> ${r.plannedDepartureTime}</p>

                            <form method="post" action="${pageContext.request.contextPath}/admin/designShipments/assign">
                                <input type="hidden" name="routeId" value="${r.id}">
                                <input type="hidden" name="shipmentId" value="${shipmentId}">

                                <button type="submit"
                                        class="btn btn-primary"
                                        style="margin-top: 1rem;">
                                    Назначить маршрут
                                </button>
                            </form>

                        </div>
                    </c:forEach>

                </div>

                <a href="${pageContext.request.contextPath}/admin/designShipments"
                   class="btn btn-secondary" style="margin-top: 2rem;">
                    Назад
                </a>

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
