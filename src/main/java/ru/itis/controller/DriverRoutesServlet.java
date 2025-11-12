package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Route;
import ru.itis.service.DriverRoutesService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/users/driver/routes")
public class DriverRoutesServlet extends HttpServlet {

    private DriverRoutesService driverRoutesService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        driverRoutesService = (DriverRoutesService) config.getServletContext().getAttribute("driverRoutesService");
    }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Route> driverRoutes = driverRoutesService.findDriverRoutes((Long) req.getSession().getAttribute("userId"));
            req.setAttribute("driverRoutes", driverRoutes);
            req.getRequestDispatcher("/jsp/driverRoutes.jsp").forward(req, resp);

        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка на сервере");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        super.doPost(req, resp);
    }
}
