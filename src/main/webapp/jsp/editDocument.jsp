<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Изменение документа</title>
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
            <h1 class="card-title">Изменение документа</h1>

            <c:if test="${not empty errors}">
                <div class="alert alert-error">${errors}</div>
            </c:if>

            <form id="documentForm" method="post" action="${pageContext.request.contextPath}/documents/document/edit">
                <div class="form-group">
                    <label for="file" class="form-label">Файл документа</label>
                    <input type="file" id="file" name="file" class="form-control" accept=".pdf,.png,.jpg,.jpeg">
                    <c:if test="${not empty doc.fileName}">
                        <p style="margin-top:8px; font-size: 0.9em; color: #555;">
                            Текущий файл: <strong>${doc.fileName}</strong>
                        </p>
                    </c:if>
                </div>

                <div class="form-group">
                    <label for="description" class="form-label">Описание документа</label>
                    <select class="form-control" id="description" name="description" required>
                        <option value="">--выберите тип документа--</option>

                        <c:choose>
                            <c:when test="${not empty shipmentId}">
                                <option value="registration"
                                    ${doc.description == 'registration' ? 'selected' : ''}>
                                    регистрация товарного знака
                                </option>
                            </c:when>
                            <c:when test="${sessionScope.role.name() == 'DRIVER'}">
                                <option value="MEDICAL_CERTIFICATE"
                                    ${doc.description == 'MEDICAL_CERTIFICATE' ? 'selected' : ''}>
                                    медицинская страховка
                                </option>
                                <option value="DRIVER_LICENSE"
                                    ${doc.description == 'DRIVER_LICENSE' ? 'selected' : ''}>
                                    водительские права
                                </option>
                            </c:when>
                            <c:otherwise>
                                <option value="PASSPORT"
                                    ${doc.description == 'PASSPORT' ? 'selected' : ''}>
                                    паспорт
                                </option>
                                <option value="INN"
                                    ${doc.description == 'INN' ? 'selected' : ''}>
                                    ИНН
                                </option>
                            </c:otherwise>
                        </c:choose>
                    </select>
                </div>

                <c:if test="${not empty shipmentId}">
                    <input type="hidden" name="shipmentId" value="${shipmentId}">
                </c:if>

                <input type="hidden" id="storedFilePath" name="storedFilePath" value="${doc.storedFilePath}">
                <input type="hidden" id="mimeType" name="mimeType" value="${doc.mimeType}">
                <input type="hidden" id="fileName" name="fileName" value="${doc.fileName}">
                <input type="hidden" name="docId" value="${doc.id}">
                <input type="hidden" name="shipmentId" value="${shipmentId}">

                <button type="submit" id="uploadBtn" class="btn btn-primary">Изменить документ</button>
                <a href="${pageContext.request.contextPath}${not empty shipmentId ? '/shipments/shipment/documents?shipmentId=' += shipmentId : '/users/user/documents'}" class="btn btn-secondary" style="margin-left: 1rem;">Отмена</a>
            </form>

        </div>
    </div>
</main>

<footer class="footer">
    <div class="container">
        &copy; 2025 ITIS_LOGISTICS — Логистическая система
    </div>
</footer>
<div id="notification"
     style="display:none; margin-top: 1rem; padding: 10px 14px; border-radius: 6px;
            font-weight: 500; background: #ffebeb; color: #a40000;">
</div>

<script>
    document.addEventListener('DOMContentLoaded', () => {
        const form = document.getElementById('documentForm');
        const fileInput = document.getElementById('file');
        const uploadBtn = document.getElementById('uploadBtn');
        const notification = document.getElementById('notification');


        function showMessage(message, type = "error") {
            notification.innerText = message;
            notification.style.display = "block";
            notification.style.background = type === "error" ? "#ffebeb" : "#e8ffe8";
            notification.style.color = type === "error" ? "#a40000" : "#006600";
        }

        form.addEventListener('submit', async (e) => {
            e.preventDefault();

            const file = fileInput.files[0];
            if (!file) {
                showMessage("Выберите файл для загрузки!");
                return;
            }

            uploadBtn.disabled = true;
            uploadBtn.innerText = "Загрузка...";

            const formData = new FormData();
            formData.append("file", file);

            try {
                const response = await fetch("${pageContext.request.contextPath}/api/uploadFile", {
                    method: "POST",
                    body: formData
                });

                if (!response.ok) {
                    showMessage("Ошибка при загрузке файла!");
                    uploadBtn.disabled = false;
                    uploadBtn.innerText = "Изменить документ";
                    return;
                }

                const data = await response.json();
                document.getElementById("fileName").value = data.fileName;
                document.getElementById("storedFilePath").value = data.storedFilePath;
                document.getElementById("mimeType").value = data.mimeType;

                form.submit();

            } catch (error) {
                showMessage("Неверные данные! поддерживаемый формат(.pdf, .jpeg, .png, .docx");
                uploadBtn.disabled = false;
                uploadBtn.innerText = "Изменить документ";
            }
        });
    });
</script>

</body>
</html>
