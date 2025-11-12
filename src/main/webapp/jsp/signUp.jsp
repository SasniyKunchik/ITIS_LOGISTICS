<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Регистрация</title>
    <link rel="stylesheet" href="/css/main.css">
</head>
<body>
<div class="container" style="max-width: 450px; padding-top: 4rem;">
    <div class="card">
        <div class="logo" style="justify-content: center; margin-bottom: 1.5rem;">
            <div class="logo-icon">L</div>
            <span>ITIS</span>
        </div>
        <h1 class="card-title" style="text-align: center; border: none;">Регистрация</h1>

        <c:if test="${not empty errors}">
            <div class="alert alert-error">${errors}</div>
        </c:if>

        <form method="post" action="/signUp">
            <div class="form-group">
                <label class="form-label" for="email">Email</label>
                <input type="email" id="email" name="email" class="form-control" required>
            </div>
            <div class="form-group">
                <label class="form-label" for="password">Пароль</label>
                <input type="password" id="password" name="password" class="form-control" required minlength="3">
            </div>
            <div class="form-group">
                <label class="form-label" for="fullName">ФИО</label>
                <input type="text" id="fullName" name="fullName" class="form-control" required>
            </div>
            <div class="form-group">
                <label class="form-label" for="role">Роль</label>
                <select id="role" name="role" class="form-control" required>
                    <option value="">-- Выберите роль --</option>
                    <option value="BUSINESS_CLIENT">Бизнес-клиент</option>
                    <option value="DRIVER">Водитель</option>
                </select>
            </div>
            <button type="submit" class="btn btn-primary btn-block">Зарегистрироваться</button>
        </form>

        <div style="text-align: center; margin-top: 1.5rem;">
            Уже есть аккаунт? <a href="/signIn" class="link">Войти</a>
        </div>
    </div>
</div>
</body>
</html>