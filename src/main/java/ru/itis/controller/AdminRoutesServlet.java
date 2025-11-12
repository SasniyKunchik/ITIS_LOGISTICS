package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Route;
import ru.itis.exception.AssigningRouteWithoutShipmentsException;
import ru.itis.service.AdminService;
import ru.itis.service.RouteService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/routes")
public class AdminRoutesServlet extends HttpServlet {

    private AdminService adminService;
    private RouteService routeService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        adminService = (AdminService) config.getServletContext().getAttribute("adminService");
        routeService = (RouteService) config.getServletContext().getAttribute("routeService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Route> routes = adminService.getRoutesList();
            req.setAttribute("routes", routes);
            req.getRequestDispatcher("/jsp/adminRoutes.jsp").forward(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка сервера");
        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Long routeId = Long.parseLong(req.getParameter("routeId"));
            if (req.getParameter("startRoute") != null) {
                adminService.assignRouteShipments(routeId);
                resp.sendRedirect("/admin/routes");
            }
            else {
                routeService.deleteRoute(routeId);
                resp.sendRedirect("/admin/routes");
            }
        } catch (NumberFormatException | SQLException e) {
            req.setAttribute("errors", "неверный формат идентификатора");
            doGet(req, resp);
        } catch (AssigningRouteWithoutShipmentsException | IllegalStateException e){
            req.setAttribute("errors", e.getMessage());
            doGet(req, resp);
        }
    }
}