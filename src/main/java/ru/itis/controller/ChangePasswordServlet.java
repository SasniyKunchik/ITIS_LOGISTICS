package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.exception.IllegalPasswordException;
import ru.itis.service.UserService;

import java.io.IOException;
import java.sql.SQLException;


@WebServlet("/users/user/changePassword")
public class ChangePasswordServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        userService = (UserService) config.getServletContext().getAttribute("userService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/jsp/changePassword.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String oldPassword = req.getParameter("oldPassword");
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");

        if (newPassword == null || newPassword.length() < 3) {
            req.getRequestDispatcher("/jsp/changePassword.jsp").forward(req, resp);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            req.getRequestDispatcher("/jsp/changePassword.jsp").forward(req, resp);
            return;
        }

        try {
            Long userId = (Long) req.getSession().getAttribute("userId");
            userService.changePassword(userId, oldPassword, newPassword);

            resp.sendRedirect(req.getContextPath() + "/users/userProfile");

        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Ошибка на стороне сервера");

        } catch (IllegalPasswordException e) {
            req.setAttribute("errors", "Текущий пароль введен неверно");
            req.getRequestDispatcher("/jsp/changePassword.jsp").forward(req, resp);
        }
    }
}
