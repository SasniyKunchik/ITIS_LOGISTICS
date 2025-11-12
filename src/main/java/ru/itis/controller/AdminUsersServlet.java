package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.User;
import ru.itis.entity.enums.UserRole;
import ru.itis.service.AdminService;
import ru.itis.service.UserService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;

@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {

    private AdminService adminService;
    private UserService userService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        adminService = (AdminService) config.getServletContext().getAttribute("adminService");
        userService = (UserService) config.getServletContext().getAttribute("userService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<User> users = adminService.getUsersList();
            req.setAttribute("users", users);
            req.getRequestDispatcher("/jsp/adminUsers.jsp").forward(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка на сервере");
        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getParameter("email") != null){
            String email = req.getParameter("email");
            try {
                Long userId = userService.findByEmail(email).getId();
                resp.sendRedirect("/admin/users/user/documents?userId="+userId);
                return;
            } catch (SQLException e) {
                req.setAttribute("errors", "ошибка ввода данных");
                doGet(req, resp);
                return;
            } catch(NoSuchElementException e){
                req.setAttribute("errors", e.getMessage());
                doGet(req, resp);
                return;
            }
        }
        Long id = Long.valueOf(req.getParameter("userId"));
        UserRole role = UserRole.valueOf(req.getParameter("userRole"));
        try {
            adminService.deleteSleepyUser(id, role);
            resp.sendRedirect("/admin/users");
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка на сервере");
        } catch (IllegalStateException e){
            req.setAttribute("errors", e.getMessage());
            doGet(req, resp);
            req.getRequestDispatcher("/jsp/adminUsers.jsp").forward(req, resp);
        }
    }
}
