<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Маршруты</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
</head>
<body>

<header class="header">
  <div class="container">
    <a href="${pageContext.request.contextPath}/admin/dashboard" class="logo">
      <div class="logo-icon">A</div>
      <span>ADMIN PANEL</span>
    </a>
  </div>
</header>

<main class="main-content">
  <div class="container">

    <div class="card">
      <h1 class="card-title">Маршруты</h1>

      <c:if test="${not empty errors}">
        <div class="alert alert-error">${errors}</div>
      </c:if>

      <div style="margin-bottom: 1.5rem;">
        <a href="${pageContext.request.contextPath}/admin/routes/create"
           class="btn btn-primary">
          Создать маршрут
        </a>
      </div>

      <c:if test="${empty routes}">
        <p>Маршруты отсутствуют.</p>
        <a href="${pageContext.request.contextPath}/admin/dashboard"
           class="btn btn-secondary" style="margin-top: 1rem;">
          Назад
        </a>
      </c:if>

      <c:if test="${not empty routes}">
        <table style="width:100%; border-collapse: collapse;">
          <thead>
          <tr style="border-bottom: 2px solid var(--color-border); text-align: left;">
            <th style="padding: 0.75rem;">ID</th>
            <th style="padding: 0.75rem;">Водитель ID</th>
            <th style="padding: 0.75rem;">Откуда</th>
            <th style="padding: 0.75rem;">Куда</th>
            <th style="padding: 0.75rem;">Статус</th>
            <th style="padding: 0.75rem;">Действие</th>
          </tr>
          </thead>

          <tbody>
          <c:forEach var="r" items="${routes}">
            <tr>
              <td>#${r.id}</td>
              <td>${r.driverId}</td>
              <td>${r.departureLocation}</td>
              <td>${r.destinationLocation}</td>
              <td>${r.plannedDepartureTime}</td>
              <td>${r.status}</td>

              <td style="display:flex; gap:0.5rem;">


                <c:if test="${r.status.name() == 'PLANNED'}">
                  <form method="post" action="${pageContext.request.contextPath}/admin/routes">
                    <input type="hidden" name="routeId" value="${r.id}">
                    <input type="hidden" name="startRoute" value="true">
                    <button type="submit" class="btn btn-primary">Отправить</button>
                  </form>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/admin/routes">
                  <input type="hidden" name="routeId" value="${r.id}">
                  <button type="submit" class="btn btn-danger">Удалить</button>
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
    © 2025 ITIS_LOGISTICS — Admin Panel
  </div>
</footer>

</body>
</html>
