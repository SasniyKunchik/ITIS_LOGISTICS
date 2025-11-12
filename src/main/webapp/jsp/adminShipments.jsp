<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Админ — Заказы</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
</head>
<body>

<header class="header">
    <div class="container">
        <a href="${pageContext.request.contextPath}/admin/dashboard" class="logo">
            <div class="logo-icon">A</div>
            <span>ITIS ADMIN</span>
        </a>
    </div>
</header>

<main class="main-content">
    <div class="container">
        <div class="card">
            <h1 class="card-title">Управление заказами</h1>

            <c:if test="${not empty errors}">
                <div class="alert alert-error">${errors}</div>
            </c:if>

            <form method="post" class="form-group" action="" style="margin-bottom: 1.5rem;">
                <label class="form-label">Учёт документов для отправки</label>
                <div style="display:flex; gap: 10px;">
                    <input type="number" name="shipmentId" class="form-control" placeholder="Введите ID отправки" required>
                    <button class="btn btn-primary">Открыть</button>
                </div>
            </form>

            <c:if test="${empty shipments}">
                <p>Нет заказов.</p>
            </c:if>

            <c:if test="${not empty shipments}">
                <table class="admin-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Отправитель (UserID)</th>
                        <th>Получатель</th>
                        <th>Адрес</th>
                        <th>Вес</th>
                        <th>Статус</th>
                        <th>Описание</th>
                        <th>Действия</th>
                    </tr>
                    </thead>

                    <tbody>
                    <c:forEach var="s" items="${shipments}">
                        <tr>
                            <td>${s.id}</td>
                            <td>${s.userId}</td>
                            <td>${s.recipientName}</td>
                            <td>${s.recipientAddress}</td>
                            <td>${s.weightKg} кг</td>
                            <td>${s.status}</td>

                            <td class="desc-cell">
                                <c:choose>
                                    <c:when test="${not empty s.description}">
                                        ${s.description}
                                    </c:when>
                                    <c:otherwise>
                                        <i>Нет описания</i>
                                    </c:otherwise>
                                </c:choose>
                            </td>

                            <td>
                                <form method="post" style="display:inline;">
                                    <input type="hidden" name="shipmentId" value="${s.id}">
                                    <button class="btn btn-primary">Документы</button>
                                </form>

                                <form method="post" style="display:inline; margin-left:10px;">
                                    <input type="hidden" name="shipmentId" value="${s.id}">
                                    <input type="hidden" name="delete" value="true">
                                    <button class="btn btn-danger">Удалить</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>

                </table>
            </c:if>

        </div>
    </div>
</main>

<footer class="footer">
    <div class="container">
        &copy; 2025 ITIS_LOGISTICS — Admin Panel
    </div>
</footer>

</body>
</html>
