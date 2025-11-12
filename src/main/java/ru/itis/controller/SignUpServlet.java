package ru.itis.controller;


import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.dto.UserSignUpDto;
import ru.itis.entity.enums.UserRole;
import ru.itis.exception.IllegalUserInformationException;
import ru.itis.service.SignUpService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/signUp")
public class SignUpServlet extends HttpServlet {

    private SignUpService signUpService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        signUpService = (SignUpService) config.getServletContext().getAttribute("signUpService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/jsp/signUp.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String fullName = req.getParameter("fullName");
        UserRole userRole = UserRole.valueOf(req.getParameter("role"));
        try{
            signUpService.createUser(new UserSignUpDto(email, password, userRole, fullName));
            resp.sendRedirect("/signIn");
        } catch (IllegalUserInformationException e){
            req.setAttribute("errors", e.getMessage());
            req.getRequestDispatcher("/jsp/signUp.jsp").forward(req, resp);
        } catch (SQLException e){
            req.setAttribute("errors", "данный пользователь существует или данные введены некорректно");
            req.getRequestDispatcher("/jsp/signUp.jsp").forward(req, resp);
        }
    }
}
