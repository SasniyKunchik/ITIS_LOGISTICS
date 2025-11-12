<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Смена пароля</title>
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
            <h1 class="card-title">Смена пароля</h1>

            <c:if test="${not empty errors}">
                <div class="alert alert-error server-error">${errors}</div>
            </c:if>

            <div id="error-container" class="alert alert-error" style="display: none;"></div>

            <form method="post" action="${pageContext.request.contextPath}/users/user/changePassword">
                <div class="form-group">
                    <label class="form-label" for="oldPassword">Текущий пароль</label>
                    <input type="password" id="oldPassword" name="oldPassword" class="form-control" required minlength="3">
                </div>
                <div class="form-group">
                    <label class="form-label" for="newPassword">Новый пароль</label>
                    <input type="password" id="newPassword" name="newPassword" class="form-control" required minlength="3"
                           pattern=".{3,}" title="Пароль должен содержать минимум 8 символов">
                </div>
                <div class="form-group">
                    <label class="form-label" for="confirmPassword">Подтвердите новый пароль</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" class="form-control" required minlength="3">
                </div>
                <button type="submit" class="btn btn-primary btn-block">Сменить пароль</button>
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

<script>
    document.addEventListener('DOMContentLoaded', () => {
        const form = document.querySelector('form');
        const newPasswordInput = document.getElementById('newPassword');
        const confirmPasswordInput = document.getElementById('confirmPassword');
        const oldPasswordInput = document.getElementById('oldPassword');

        const errorContainer = document.getElementById('error-container');

        const serverError = document.querySelector('.server-error');

        function showError(message) {
            errorContainer.textContent = message;
            errorContainer.style.display = 'block';
        }

        function hideError() {
            errorContainer.style.display = 'none';
            if (serverError) {
                serverError.style.display = 'none';
            }
        }

        form.addEventListener('submit', function(e) {
            hideError();

            const newPassword = newPasswordInput.value;
            const confirmPassword = confirmPasswordInput.value;

            if (newPassword.length < 3) {
                e.preventDefault();
                showError('Новый пароль должен содержать минимум 3 символа');
                return;
            }

            if (newPassword !== confirmPassword) {
                e.preventDefault();
                showError('Новые пароли не совпадают!');
            }
        });
        oldPasswordInput.addEventListener('input', hideError);
        newPasswordInput.addEventListener('input', hideError);
        confirmPasswordInput.addEventListener('input', hideError);
    });
</script>
</body>
</html>