<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Мои отправки</title>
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
      <h1 class="card-title">Мои отправки</h1>

      <c:if test="${not empty isNotReady}">
        <div class="alert alert-error">
            ${isNotReady}
        </div>
      </c:if>

      <c:if test="${empty clientShipments}">
        <p>У вас пока нет отправок.</p>
      </c:if>

      <c:if test="${not empty clientShipments}">
        <table class="client-table">
          <thead>
          <tr>
            <th>ID</th>
            <th>Кому</th>
            <th>Куда</th>
            <th>Описание</th>
            <th>Статус</th>
            <th>Дата обновления</th>
            <th>Документы</th>
            <th>Действие</th>
          </tr>
          </thead>
          <tbody>
          <c:forEach var="shipment" items="${clientShipments}">
            <tr>
              <td>#${shipment.id}</td>
              <td>${shipment.recipientName}</td>
              <td>${shipment.recipientAddress}</td>

              <td class="desc-cell">
                <c:choose>
                  <c:when test="${not empty shipment.description}">
                    ${shipment.description}
                  </c:when>
                  <c:otherwise>
                    <i>Нет описания</i>
                  </c:otherwise>
                </c:choose>
              </td>

              <td>${shipment.status.name()}</td>
              <td>${shipment.updatedAt}</td>

              <c:if test="${shipment.status.name() == 'CREATED'}">
                <td>
                  <a href="/shipments/shipment/documents?shipmentId=${shipment.id}"
                     class="btn-primary" style="padding: 0.4rem 1rem; font-size: 0.9rem;">
                    Документы
                  </a>
                </td>
                <td>
                  <a href="/users/client/shipments/shipment/edit?shipmentId=${shipment.id}"
                     class="btn-primary" style="padding: 0.4rem 1rem; font-size: 0.9rem;">
                    Изменить
                  </a>
                </td>
              </c:if>
            </tr>
          </c:forEach>
          </tbody>
        </table>
      </c:if>

      <div style="margin-top: 2rem;">
        <a href="${pageContext.request.contextPath}/users/client/shipments/shipment/create" class="btn btn-primary">
          Создать новую отправку
        </a>
        <a href="${pageContext.request.contextPath}/users/userProfile" class="btn btn-secondary" style="margin-left: 1rem;">
          Назад в профиль
        </a>
      </div>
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
