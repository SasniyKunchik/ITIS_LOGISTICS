package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Shipment;
import ru.itis.service.AdminService;
import ru.itis.service.ShipmentService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;

@WebServlet("/admin/shipments")
public class AdminShipmentsServlet extends HttpServlet {

    private AdminService adminService;
    private ShipmentService shipmentService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        adminService = (AdminService) config.getServletContext().getAttribute("adminService");
        shipmentService = (ShipmentService) config.getServletContext().getAttribute("shipmentService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Shipment> shipments = adminService.getShipmentsList();
            req.setAttribute("shipments", shipments);
            req.getRequestDispatcher("/jsp/adminShipments.jsp").forward(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Ошибка на сервере");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        String shipmentIdStr = req.getParameter("shipmentId");
        String deleteFlag = req.getParameter("delete");

        if (shipmentIdStr == null || shipmentIdStr.isEmpty()) {
            req.setAttribute("errors", "Укажите ID заказа");
            doGet(req, resp);
            return;
        }

        long shipmentId;

        try {
            shipmentId = Long.parseLong(shipmentIdStr);

        } catch (NumberFormatException e) {
            req.setAttribute("errors", "ID должен быть числом");
            doGet(req, resp);
            return;
        }

        try {
            Shipment shipment = shipmentService.findShipment(shipmentId);

            if (deleteFlag == null) {
                resp.sendRedirect("/admin/shipments/documents?shipmentId=" + shipmentId);
            } else {
                adminService.deleteSleepyShipment(shipmentId, shipment.getStatus());
                resp.sendRedirect("/admin/shipments");
            }

        } catch (SQLException | IllegalStateException | NoSuchElementException e) {
            req.setAttribute("errors", e.getMessage());
            doGet(req, resp);
        }
    }
}
