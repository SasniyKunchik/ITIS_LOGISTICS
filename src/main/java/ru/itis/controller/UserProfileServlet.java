package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.entity.Notification;
import ru.itis.entity.User;
import ru.itis.entity.dto.UserViewDto;
import ru.itis.service.NotificationService;
import ru.itis.service.UserService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/users/userProfile")
public class UserProfileServlet extends HttpServlet {

    private UserService userService;
    private NotificationService notificationService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        userService = (UserService) config.getServletContext().getAttribute("userService");
        notificationService = (NotificationService) config.getServletContext().getAttribute("notificationService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Long userId = (Long) session.getAttribute("userId");
        try {
            User user = userService.findUser(userId);
            req.setAttribute("user", new UserViewDto(user.getId(), user.getEmail(), user.getFullName(), user.getPhone()));

            List<Notification> notifications = notificationService.getNotificationsForUser(userId);
            long unreadCount = notificationService.countUnreadNotificationsForUser(userId);

            req.setAttribute("notifications", notifications);
            req.setAttribute("unreadCount", unreadCount);


            req.getRequestDispatcher("/jsp/client.jsp").forward(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка на сервере");
        }
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Доступ запрещен");
            return;
        }

        try {
            List<Notification> notifications = notificationService.getNotificationsForUser(userId);
            notificationService.markNotificationsAsRead(notifications);
            resp.sendRedirect("/users/userProfile");

        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Ошибка при обновлении уведомлений");
        }
    }


}
