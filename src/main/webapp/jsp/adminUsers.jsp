<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Пользователи</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
</head>
<body>


<header class="header">
  <div class="container">
    <a href="${pageContext.request.contextPath}/admin/dashboard" class="logo">
      <div class="logo-icon">L</div>
      <span>ITIS ADMIN</span>
    </a>
  </div>
</header>


<main class="main-content">
  <div class="container">

    <div class="card">
      <h1 class="card-title">Пользователи</h1>

      <c:if test="${not empty errors}">
        <div class="alert alert-error">${errors}</div>
      </c:if>

      <form method="post" action="${pageContext.request.contextPath}/admin/users" style="margin-bottom: 2rem;">
        <div class="form-group">
          <label class="form-label">Учет документов пользователя</label>
          <input type="email" name="email" class="form-control" placeholder="Введите email...">
        </div>

        <button type="submit" class="btn btn-primary">Учет</button>
      </form>


      <c:if test="${empty users}">
        <p>Пользователей нет.</p>
      </c:if>

      <c:if test="${not empty users}">
        <table style="width:100%; border-collapse: collapse;">
          <thead>
          <tr style="border-bottom: 2px solid var(--color-border); text-align:left;">
            <th style="padding: 0.75rem;">ID</th>
            <th style="padding: 0.75rem;">Email</th>
            <th style="padding: 0.75rem;">ФИО</th>
            <th style="padding: 0.75rem;">Телефон</th>
            <th style="padding: 0.75rem;">Роль</th>
            <th style="padding: 0.75rem;">Действие</th>
          </tr>
          </thead>
          <tbody>
          <c:forEach var="u" items="${users}">
            <tr style="border-bottom: 1px solid var(--color-border);">
              <td style="padding: 0.75rem;">${u.id}</td>
              <td style="padding: 0.75rem;">${u.email}</td>
              <td style="padding: 0.75rem;">${u.fullName}</td>
              <td style="padding: 0.75rem;">${u.phone}</td>
              <td style="padding: 0.75rem;">${u.role}</td>
              <td style="padding: 0.75rem;">
                <form method="post" action="${pageContext.request.contextPath}/admin/users" style="display:inline;">
                  <input type="hidden" name="userId" value="${u.id}">
                  <input type="hidden" name="userRole" value="${u.role}">
                  <button class="btn btn-secondary" style="background:#dc2626;">
                    Удалить
                  </button>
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
    &copy; 2025 ITIS_LOGISTICS — Админ-панель
  </div>
</footer>

</body>
</html>
