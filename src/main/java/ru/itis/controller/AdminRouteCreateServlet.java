package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Route;
import ru.itis.entity.User;
import ru.itis.service.AdminService;
import ru.itis.service.RouteService;
import ru.itis.service.UserService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@WebServlet("/admin/routes/create")
public class AdminRouteCreateServlet extends HttpServlet {

    private AdminService adminService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        adminService = (AdminService) config.getServletContext().getAttribute("adminService");

    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<User> freeDrivers = adminService.findFreeDrivers();
            req.setAttribute("drivers", freeDrivers);
            req.getRequestDispatcher("/jsp/adminRouteCreate.jsp").forward(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка сервера");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long driverId = Long.parseLong(req.getParameter("driverId"));
        String depLoc = req.getParameter("departureLocation");
        String destLoc = req.getParameter("destinationLocation");
        LocalDateTime plannedDepTime = LocalDateTime.parse(req.getParameter("plannedDepTime"));
        try {
            adminService.addRoute(Route.builder()
                    .driverId(driverId)
                    .departureLocation(depLoc)
                    .destinationLocation(destLoc)
                    .plannedDepartureTime(plannedDepTime)
                    .build());
            resp.sendRedirect("/admin/routes");
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "некорректные данные");
        }

    }
}
