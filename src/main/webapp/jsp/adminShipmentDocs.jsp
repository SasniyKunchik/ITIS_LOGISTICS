<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Документы заказа</title>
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

      <h1 class="card-title">Документы заказа #${shipmentId}</h1>


      <c:if test="${empty docs}">
        <p>Нет неподтвержденных документов.</p>

        <a href="${pageContext.request.contextPath}/admin/shipments"
           class="btn btn-secondary" style="margin-top:1rem;">Назад</a>
      </c:if>

      <c:if test="${not empty docs}">
        <div style="display:flex; flex-direction:column; gap:1.5rem; margin-top:1.5rem;">

          <c:forEach var="doc" items="${docs}">

            <div class="card" style="padding:1.2rem;">
              <h2 style="margin-bottom:0.5rem;">Документ #${doc.id}</h2>

              <p><strong>Тип:</strong> ${doc.mimeType}</p>
              <p><strong>Описание:</strong> ${doc.description}</p>


              <c:choose>

                <c:when test="${doc.mimeType.startsWith('image/')}">
                  <%--
                    ИЗМЕНЕНИЕ: Путь теперь ведет к /files/ + имя файла из БД.
                    В doc.storedFilePath теперь хранится просто "uuid.jpg", а не "uploads/uuid.jpg".
                  --%>
                  <img src="${pageContext.request.contextPath}/files/${doc.storedFilePath}"
                       alt="Документ"
                       style="max-width:300px; border:1px solid #ccc; border-radius:8px; margin-bottom:1rem;">
                </c:when>

                <c:when test="${doc.mimeType eq 'application/pdf'}">
                  <%-- ИЗМЕНЕНИЕ: То же самое для PDF --%>
                  <iframe src="${pageContext.request.contextPath}/files/${doc.storedFilePath}"
                          width="400" height="500"
                          style="border:1px solid #ccc; border-radius:8px; margin-bottom:1rem;">
                  </iframe>
                </c:when>

                <c:otherwise>
                  <p>(Предпросмотр недоступен)</p>
                </c:otherwise>

              </c:choose>


              <form method="post" style="display:flex; gap:10px;">

                <input type="hidden" name="docId" value="${doc.id}">
                <input type="hidden" name="shipmentId" value="${shipmentId}">

                <button name="status" value="APPROVED"
                        class="btn btn-primary">APPROVE</button>

                <button name="status" value="REJECTED"
                        class="btn btn-danger">REJECT</button>
              </form>

            </div>
          </c:forEach>

        </div>

        <a href="${pageContext.request.contextPath}/admin/shipments"
           class="btn btn-secondary" style="margin-top:1.5rem;">Назад</a>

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
