package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Route;
import ru.itis.service.AdminService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;

@WebServlet("/admin/designShipments/assign")
public class AdminAssignDesignShipmentServlet extends HttpServlet {

    private AdminService adminService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        adminService = (AdminService) config.getServletContext().getAttribute("adminService");

    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String shipmentIdStr = req.getParameter("shipmentId");
        if (shipmentIdStr == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Идентификатор отправки обязателен");
            return;
        }
        Long shipmentId = null;
        try {
            shipmentId = Long.parseLong(shipmentIdStr);

            List<Route> routes = adminService.getPlannedRoutesByShipment(shipmentId);
            req.setAttribute("routes", routes);
            req.setAttribute("shipmentId", shipmentId);
            req.getRequestDispatcher("/jsp/adminAssignDesignShipment.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Некорректный идентификатор отправки");
        }   catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "некоректные данные");
        } catch (NoSuchElementException e){
            resp.sendRedirect("/admin/designShipments");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long routeId = Long.parseLong(req.getParameter("routeId"));
        Long shipmentId = Long.parseLong(req.getParameter("shipmentId"));
        try {
            adminService.connectRouteShipment(routeId, shipmentId);
            resp.sendRedirect("/admin/designShipments");
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "некорректный ввод");
        }

    }
}
