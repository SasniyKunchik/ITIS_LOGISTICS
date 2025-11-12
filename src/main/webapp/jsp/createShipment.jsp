<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Создание отправления</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
</head>
<body>

<header class="header">
    <div class="container">
        <a href="${pageContext.request.contextPath}/users/client/shipments" class="logo">
            <div class="logo-icon">L</div>
            <span>ITIS</span>
        </a>
    </div>
</header>

<main class="main-content">
    <div class="container">
        <div class="card">
            <h1 class="card-title">Создание отправления</h1>

            <c:if test="${not empty errorMessage}">
                <div class="alert alert-error" style="margin-bottom: 15px;">
                        ${errorMessage}
                </div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/users/client/shipments/shipment/create">

                <div class="form-group">
                    <label for="recipientName" class="form-label">Имя получателя</label>
                    <input type="text" id="recipientName" name="recipientName"
                           class="form-control"
                           value="${recipientName != null ? recipientName : ''}" required>
                </div>

                <div class="form-group">
                    <label for="recipientAddress" class="form-label">Адрес получателя</label>
                    <input type="text" id="recipientAddress" name="recipientAddress"
                           class="form-control"
                           value="${recipientAddress != null ? recipientAddress : ''}" required>
                </div>

                <div class="form-group">
                    <label for="weight" class="form-label">Вес (кг)</label>
                    <input type="text" id="weight" name="weight"
                           class="form-control"
                           value="${weight != null ? weight : ''}" required>
                </div>

                <div class="form-group">
                    <label for="dimension" class="form-label">Габариты (см)</label>
                    <input type="text" id="dimension" name="dimension"
                           class="form-control"
                           placeholder="например: 30x20x10"
                           value="${dimension != null ? dimension : ''}" required>
                </div>

                <div class="form-group">
                    <label for="description" class="form-label">Описание отправления</label>
                    <textarea id="description" name="description"
                              class="form-control"
                              rows="3"
                              placeholder="Например: Хрупкий товар, стекло или электроника"
                              maxlength="500">${description != null ? description : ''}</textarea>
                    <small class="form-text">До 500 символов</small>
                </div>

                <button type="submit" class="btn btn-primary">Создать отправление</button>
                <a href="${pageContext.request.contextPath}/users/client/shipments" class="btn btn-secondary" style="margin-left:1rem;">Отмена</a>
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
