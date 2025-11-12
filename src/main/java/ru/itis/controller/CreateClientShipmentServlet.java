package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Shipment;
import ru.itis.exception.IllegalLocationException;
import ru.itis.exception.IllegalUserInformationException;
import ru.itis.service.DocumentService;
import ru.itis.service.ShipmentService;

import java.io.IOException;
import java.sql.SQLException;


@WebServlet("/users/client/shipments/shipment/create")
public class CreateClientShipmentServlet extends HttpServlet {

    private ShipmentService shipmentService;
    private DocumentService documentService;


    @Override
    public void init(ServletConfig config) throws ServletException {
        shipmentService = (ShipmentService) config.getServletContext().getAttribute("shipmentService");
        documentService = (DocumentService) config.getServletContext().getAttribute("documentService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = (Long) req.getSession().getAttribute("userId");
        try {
            if (!documentService.isClientReadyToMakeShipment(userId)){
                req.getSession().setAttribute("isNotReady", true);
                resp.sendRedirect("/users/client/shipments");
                return;
            }
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка на стороне сервера");
        }
        req.getRequestDispatcher("/jsp/createShipment.jsp").forward(req, resp);
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        Long userId = (Long) req.getSession().getAttribute("userId");

        String name = req.getParameter("recipientName");
        String address = req.getParameter("recipientAddress");
        String weightStr = req.getParameter("weight");
        String dimension = req.getParameter("dimension");
        String description = req.getParameter("description");

        try {
            Double weight = Double.valueOf(weightStr);

            shipmentService.createShipment(Shipment.builder()
                    .userId(userId)
                    .recipientName(name)
                    .recipientAddress(address)
                    .weightKg(weight)
                    .dimensionsCm(dimension)
                            .description(description)
                    .build());

            resp.sendRedirect("/users/client/shipments");

        } catch (NumberFormatException e) {
            returnWithError(req, resp,
                    "Вес должен быть числом.",
                    name, address, weightStr, dimension, description);

        } catch (IllegalLocationException | IllegalUserInformationException e) {
            returnWithError(req, resp,
                    e.getMessage(),
                    name, address, weightStr, dimension, description);

        } catch (SQLException e) {
            returnWithError(req, resp,
                    "Ошибка при создании отправления. Проверьте введённые данные.",
                    name, address, weightStr, dimension, description);
        }
    }


    private void returnWithError(HttpServletRequest req, HttpServletResponse resp,
                                 String message, String name, String address,
                                 String weightStr, String dimension, String description)
            throws ServletException, IOException {

        req.setAttribute("errorMessage", message);
        req.setAttribute("recipientName", name);
        req.setAttribute("recipientAddress", address);
        req.setAttribute("weight", weightStr);
        req.setAttribute("dimension", dimension);
        req.setAttribute("description", description);

        req.getRequestDispatcher("/jsp/createShipment.jsp").forward(req, resp);
    }

}
