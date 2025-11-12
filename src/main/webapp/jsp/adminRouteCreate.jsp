<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Создать маршрут</title>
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
      <h1 class="card-title">Создать маршрут</h1>

      <c:if test="${not empty errors}">
        <div class="alert alert-error">${errors}</div>
      </c:if>

      <form method="post" action="${pageContext.request.contextPath}/admin/routes/create">

        <div class="form-group">
          <label class="form-label" for="driverId">Водитель</label>
          <select id="driverId" name="driverId" class="form-control" required>
            <option value="">-- Выберите водителя --</option>

            <c:forEach var="d" items="${drivers}">
              <option value="${d.id}">
                #${d.id} — ${d.fullName} (${d.email})
              </option>
            </c:forEach>
          </select>
        </div>

        <div class="form-group">
          <label class="form-label" for="departureLocation">Пункт отправления</label>
          <input type="text"
                 id="departureLocation"
                 name="departureLocation"
                 class="form-control"
                 placeholder="Например: г. Казань, ул. Баумана, 10"
                 required>
        </div>

        <div class="form-group">
          <label class="form-label" for="destinationLocation">Пункт назначения</label>
          <input type="text"
                 id="destinationLocation"
                 name="destinationLocation"
                 class="form-control"
                 placeholder="Например: г. Москва, ул. Тверская, 5"
                 required>
        </div>

        <div class="form-group">
          <label class="form-label" for="plannedDepTime">Планируемое время отправления</label>
          <input type="datetime-local"
                 id="plannedDepTime"
                 name="plannedDepTime"
                 class="form-control"
                 required>
        </div>

        <button class="btn btn-primary" type="submit">Создать маршрут</button>

        <a href="${pageContext.request.contextPath}/admin/routes"
           class="btn btn-secondary" style="margin-left: 1rem;">
          Назад
        </a>

      </form>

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
