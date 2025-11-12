package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.entity.User;
import ru.itis.entity.dto.UserViewDto;
import ru.itis.exception.IllegalUserInformationException;
import ru.itis.service.UserService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/users/userProfile/edit")
public class EditUserProfileServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        userService = (UserService) config.getServletContext().getAttribute("userService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            resp.sendRedirect("/signIn");
            return;
        }

        try {
            User user = userService.findUser(userId);
            req.setAttribute("user", new UserViewDto(
                    user.getId(), user.getEmail(), user.getFullName(), user.getPhone()
            ));
            req.getRequestDispatcher("/jsp/editUserProfile.jsp").forward(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка на сервере");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = (Long) req.getSession().getAttribute("userId");
        String email = req.getParameter("email");
        String fullName = req.getParameter("fullName");
        String phone = req.getParameter("phone");
        try {
            userService.updateUser(new UserViewDto(id, email, fullName, phone));
            resp.sendRedirect("/users/userProfile");

        } catch (SQLException e) {

            req.setAttribute("errors", "данные введены некоректно");
            req.setAttribute("user", new UserViewDto(id, email, fullName, phone));
            req.getRequestDispatcher("/jsp/errors/editUserProfile.jsp").forward(req, resp);
        } catch (IllegalUserInformationException e){
            req.setAttribute("errors", e.getMessage());
            req.setAttribute("user", new UserViewDto(id, email, fullName, phone));
            req.getRequestDispatcher("/jsp/errors/editUserProfile.jsp").forward(req, resp);
        }

    }
}
