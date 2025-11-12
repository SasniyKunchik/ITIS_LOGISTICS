package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Shipment;
import ru.itis.service.AdminService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;


@WebServlet("/admin/designShipments")
public class AdminDesignShipmentServlet extends HttpServlet {

    private AdminService adminService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        adminService = (AdminService) config.getServletContext().getAttribute("adminService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Shipment> shipments = adminService.getFreeShipments();
            req.setAttribute("shipments", shipments);
            req.getRequestDispatcher("/jsp/adminDesignShipments.jsp").forward(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка на сервере");

        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        super.doPost(req, resp);
    }
}
