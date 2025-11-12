package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Document;
import ru.itis.entity.enums.DocumentStatus;
import ru.itis.service.AdminService;
import ru.itis.service.UserService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;


@WebServlet("/admin/users/user/documents")
public class AdminUserDocsServlet extends HttpServlet {

    private AdminService adminService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        adminService = (AdminService) config.getServletContext().getAttribute("adminService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String userIdStr = req.getParameter("userId");

        if (userIdStr == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Идентификатор пользователя обязателен");
            return;
        }
        try {
            Long userId = Long.parseLong(userIdStr);
            List<Document> docs = adminService.getUnApprovedUserDocs(userId);
            req.setAttribute("docs", docs);
            req.getRequestDispatcher("/jsp/adminUserDocs.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Некорректный идентификатор пользователя");
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "некоректные данные");
        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long docId = Long.parseLong(req.getParameter("docId"));
        Long userId = Long.parseLong(req.getParameter("userId"));
        DocumentStatus documentStatus = DocumentStatus.valueOf(req.getParameter("status"));
        try {
            adminService.updateDocs(docId, documentStatus);
            resp.sendRedirect("/admin/users/user/documents?userId="+userId);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка на сервере");
        }
    }
}
