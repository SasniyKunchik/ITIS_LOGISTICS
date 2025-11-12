<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Редактирование отправления</title>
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
            <h1 class="card-title">Редактирование отправления</h1>

            <c:if test="${not empty errors}">
                <div class="alert alert-error" style="margin-bottom: 15px;">
                        ${errors}
                </div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/users/client/shipments/shipment/edit">
                <input type="hidden" name="shipmentId" value="${param.shipmentId}">

                <div class="form-group">
                    <label for="recipientName" class="form-label">Имя получателя</label>
                    <input type="text" id="recipientName" name="recipientName"
                           class="form-control"
                           value="${shipment != null ? shipment.recipientName : param.recipientName}"
                           required>
                </div>

                <div class="form-group">
                    <label for="recipientAddress" class="form-label">Адрес получателя</label>
                    <input type="text" id="recipientAddress" name="recipientAddress"
                           class="form-control"
                           value="${shipment != null ? shipment.recipientAddress : param.recipientAddress}"
                           required>
                </div>

                <div class="form-group">
                    <label for="weight" class="form-label">Вес (кг)</label>
                    <input type="text" id="weight" name="weight"
                           class="form-control"
                           value="${shipment != null ? shipment.weightKg : param.weight}"
                           required>
                </div>

                <div class="form-group">
                    <label for="dimension" class="form-label">Габариты (см)</label>
                    <input type="text" id="dimension" name="dimension"
                           class="form-control"
                           placeholder="например: 30x20x10"
                           value="${shipment != null ? shipment.dimensionsCm : param.dimension}"
                           required>
                </div>

                <div class="form-group">
                    <label for="description" class="form-label">Описание отправления</label>
                    <textarea id="description" name="description"
                              class="form-control"
                              rows="3"
                              placeholder="Например: Хрупкий товар, электроника, продукты"
                              maxlength="500">${shipment != null ? shipment.description : param.description}</textarea>
                    <small class="form-text">До 500 символов</small>
                </div>

                <button type="submit" class="btn btn-primary">Сохранить изменения</button>
                <a href="${pageContext.request.contextPath}/users/client/shipments"
                   class="btn btn-secondary" style="margin-left: 1rem;">Отмена</a>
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
