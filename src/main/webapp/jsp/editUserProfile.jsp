<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Редактировать профиль</title>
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
      <h1 class="card-title">Редактировать профиль</h1>

      <c:if test="${not empty errors}">
        <div class="alert alert-error">${errors}</div>
      </c:if>

      <form method="post" action="${pageContext.request.contextPath}/users/userProfile/edit">
        <input type="hidden" name="id" value="${user.id}">

        <div class="form-group">
          <label class="form-label" for="email">Email</label>
          <input type="email" id="email" name="email" class="form-control" value="${user.email}" required>
        </div>
        <div class="form-group">
          <label class="form-label" for="fullName">ФИО</label>
          <input type="text" id="fullName" name="fullName" class="form-control" value="${user.fullName}" required>
        </div>
        <div class="form-group">
          <label class="form-label" for="phone">Телефон</label>
          <input type="tel" id="phone" name="phone" class="form-control" value="${user.phone}">
        </div>

        <button type="submit" class="btn btn-primary btn-block">Сохранить изменения</button>
      </form>

      <div style="margin-top: 1.5rem; text-align: center;">
        <a href="${pageContext.request.contextPath}/users/userProfile" class="link">← Вернуться в профиль</a>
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