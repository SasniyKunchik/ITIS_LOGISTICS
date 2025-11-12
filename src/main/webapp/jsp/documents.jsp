<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Мои документы</title>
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
      <h1 class="card-title">${not empty shipmentId ? 'Документы отправления' : 'Мои документы'}</h1>


      <c:if test="${empty userDocuments}">
        <p>Вы ещё не загрузили ни одного документа.</p>
        <div style="margin-top: 1.5rem;">
          <c:choose>
            <c:when test="${not empty shipmentId}">
              <a href="${pageContext.request.contextPath}/documents/document/create?shipmentId=${shipmentId}" class="btn btn-primary">
                Загрузить документ
              </a>
            </c:when>
            <c:otherwise>
              <a href="${pageContext.request.contextPath}/documents/document/create" class="btn btn-primary">
                Загрузить документ
              </a>
            </c:otherwise>
          </c:choose>

          <a href="${pageContext.request.contextPath}/users/userProfile" class="btn btn-secondary" style="margin-left: 1rem;">
            Назад в профиль
          </a>
        </div>
      </c:if>

      <c:if test="${not empty userDocuments}">
        <table style="width:100%; border-collapse: collapse;">
          <thead>
          <tr style="border-bottom: 2px solid var(--color-border); text-align: left;">
            <th style="padding: 0.75rem;">ID</th>
            <th style="padding: 0.75rem;">Название</th>
            <th style="padding: 0.75rem;">Тип</th>
            <th style="padding: 0.75rem;">Дата загрузки</th>
            <th style="padding: 0.75rem;">Статус</th>
            <th style="padding: 0.75rem;">Действие</th>
          </tr>
          </thead>
          <tbody>
          <c:forEach var="doc" items="${userDocuments}">
            <tr style="border-bottom: 1px solid var(--color-border);">
              <td style="padding: 0.75rem;">#${doc.id}</td>
              <td style="padding: 0.75rem;">${doc.fileName}</td>
              <td style="padding: 0.75rem;">${doc.description}</td>
              <td style="padding: 0.75rem;">${doc.uploadedAt}</td>
              <td style="padding: 0.75rem;">
                <c:choose>
                  <c:when test="${doc.documentStatus.name() == 'APPROVED'}">✅ Подтверждён</c:when>
                  <c:when test="${doc.documentStatus.name() == 'REJECTED'}">❌ Отклонён</c:when>
                  <c:otherwise>⏳ На проверке</c:otherwise>
                </c:choose>
              </td>
              <c:if test="${doc.documentStatus == 'PENDING'}">
                <td style="padding: 0.75rem;">
                  <a href="/documents/document/edit?docId=${doc.id}${not empty shipmentId ? '&shipmentId=' += shipmentId : ''}"
                     class="btn btn-primary" style="padding: 0.4rem 1rem; font-size: 0.9rem;">
                    Изменить
                  </a>
                </td>
              </c:if>
              <c:if test="${not empty canDelete}">
                <td style="padding: 0.75rem;">
                  <form method="post" action="${pageContext.request.contextPath}/users/user/documents" style="display:inline;">
                    <input type="hidden" name="docId" value="${doc.id}">
                    <button class="btn btn-secondary" style="background:#dc2626;">
                      Удалить
                    </button>
                  </form>
                </td>
              </c:if>
            </tr>
          </c:forEach>
          </tbody>
        </table>

        <div style="margin-top: 2rem;">
          <a href="/documents/document/create${not empty shipmentId ? '?shipmentId=' += shipmentId : ''}" class="btn btn-primary">
            Загрузить новый документ
          </a>
          <a href="${not empty shipmentId ? '/users/client/shipments' : '/users/userProfile'}" class="btn btn-secondary" style="margin-left: 1rem;">
            Назад в ${not empty shipmentId ? 'отправление' : 'профиль'}
          </a>
        </div>
      </c:if>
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
