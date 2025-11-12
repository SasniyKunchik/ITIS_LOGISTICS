<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Документы пользователя</title>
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
            <h1 class="card-title">Документы пользователя</h1>

            <c:if test="${empty docs}">
                <p>У пользователя нет документов, ожидающих подтверждения.</p>
                <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-secondary" style="margin-top:1rem;">
                    Назад
                </a>
            </c:if>

            <c:if test="${not empty docs}">
                <div style="display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 1.5rem; margin-top: 1rem;">

                    <c:forEach var="doc" items="${docs}">

                        <div class="card" style="padding: 1rem;">
                            <h3 style="margin-bottom: 0.5rem;">Документ #${doc.id}</h3>

                            <p><strong>Тип:</strong> ${doc.mimeType}</p>
                            <p><strong>Описание:</strong>
                                <c:choose>
                                    <c:when test="${empty doc.description}">
                                        нет описания
                                    </c:when>
                                    <c:otherwise>
                                        ${doc.description}
                                    </c:otherwise>
                                </c:choose>
                            </p>

                            <div style="margin-top: 1rem; text-align:center;">
                                <img src="${pageContext.request.contextPath}/files/${doc.storedFilePath}"
                                     alt="Документ"
                                     style="max-width: 100%; max-height: 250px; border: 1px solid #ccc; border-radius: 8px;">
                            </div>

                            <form method="post" action="${pageContext.request.contextPath}/admin/users/user/documents"
                                  style="margin-top: 1rem; display:flex; gap:0.5rem; justify-content:center;">

                                <input type="hidden" name="docId" value="${doc.id}">
                                <input type="hidden" name="status" value="APPROVED">
                                <input type="hidden" name="userId" value="${doc.userId}">

                                <button class="btn btn-primary" style="padding:0.5rem 1rem;">APPROVE</button>
                            </form>

                            <form method="post" action="${pageContext.request.contextPath}/admin/users/user/documents"
                                  style="margin-top: 0.5rem; display:flex; gap:0.5rem; justify-content:center;">

                                <input type="hidden" name="docId" value="${doc.id}">
                                <input type="hidden" name="status" value="REJECTED">
                                <input type="hidden" name="userId" value="${doc.userId}">

                                <button class="btn btn-secondary" style="padding:0.5rem 1rem; background:#dc2626;">
                                    REJECT
                                </button>
                            </form>

                        </div>

                    </c:forEach>

                </div>

                <div style="margin-top: 2rem;">
                    <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-secondary">Назад</a>
                </div>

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
