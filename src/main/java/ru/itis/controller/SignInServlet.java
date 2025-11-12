package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.entity.User;
import ru.itis.entity.dto.UserSignInDto;
import ru.itis.exception.IllegalUserInformationException;
import ru.itis.exception.IllegalPasswordException;
import ru.itis.service.SignInService;

import java.io.IOException;
import java.sql.SQLException;


@WebServlet("/signIn")
public class SignInServlet extends HttpServlet {

    private SignInService signInService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        signInService = (SignInService) config.getServletContext().getAttribute("signInService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/jsp/signIn.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        HttpSession session = req.getSession();

        try {
            User user = signInService.signInUser(new UserSignInDto(email, password));
            session.setAttribute("authenticated", true);
            session.setAttribute("role", user.getRole());
            session.setAttribute("userId", user.getId());
            String redirectUrl;
            switch (user.getRole()) {
                case BUSINESS_CLIENT, DRIVER:
                    redirectUrl = "/users/userProfile";
                    break;
                case ADMIN:
                    redirectUrl = "/admin/dashboard";
                    break;
                default:
                    throw new IllegalStateException("Неизвестная роль: " + user.getRole());
            }

            resp.sendRedirect(redirectUrl);

        } catch (IllegalUserInformationException | IllegalPasswordException e) {
            returnError(req, resp, e.getMessage());
        } catch (SQLException e){
            returnError(req, resp, "нету такого пользователя");
        }
    }

    private void returnError(HttpServletRequest req, HttpServletResponse resp, String message) throws ServletException, IOException {
        req.setAttribute("errors", message);
        req.getRequestDispatcher("/jsp/signIn.jsp").forward(req, resp);
    }
}
