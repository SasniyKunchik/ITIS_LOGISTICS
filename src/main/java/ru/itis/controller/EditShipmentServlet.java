package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Shipment;
import ru.itis.entity.enums.ShipmentStatus;
import ru.itis.service.ClientShipmentsService;
import ru.itis.service.ShipmentService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;

@WebServlet("/users/client/shipments/shipment/edit")
public class EditShipmentServlet extends HttpServlet {

    private ClientShipmentsService clientShipmentsService;
    private ShipmentService shipmentService;


    @Override
    public void init(ServletConfig config) throws ServletException {
        clientShipmentsService = (ClientShipmentsService) config.getServletContext().getAttribute("clientShipmentsService");
        shipmentService = (ShipmentService) config.getServletContext().getAttribute("shipmentService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String shipmentIdStr = req.getParameter("shipmentId");
        Long userId = (Long) req.getSession().getAttribute("userId");
        Long shipmentId = null;
        if (shipmentIdStr != null){

            try{
                shipmentId = Long.parseLong(shipmentIdStr);
                if (shipmentId <= 0 || !clientShipmentsService.isClientShipment(userId, shipmentId)){
                    throw new NumberFormatException();
                }
                req.setAttribute("shipment", shipmentService.findShipment(shipmentId));
                req.getRequestDispatcher("/jsp/editShipment.jsp").forward(req, resp);
            } catch (NumberFormatException e){
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "неверно введен параметр(должно быть число) или такого заказа у вас нет");
            } catch (SQLException e){
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "такого shipment нет");
            }
        }
        else{
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "идентификатор заказа обязателен");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String shipmentIdStr = req.getParameter("shipmentId");
        Long userId = (Long) req.getSession().getAttribute("userId");
        Long shipmentId = null;
        if (shipmentIdStr != null){

            try{
                shipmentId = Long.parseLong(shipmentIdStr);
                if (shipmentId <= 0 || !clientShipmentsService.isClientShipment(userId, shipmentId)){
                    throw new NumberFormatException();
                }
                String recipientName = req.getParameter("recipientName");
                String recipientAddress = req.getParameter("recipientAddress");
                String weightStr = req.getParameter("weight");
                String dimension = req.getParameter("dimension");
                Double weight = Double.valueOf(weightStr);
                String description = req.getParameter("description");

                shipmentService.update(Shipment.builder()
                                .id(shipmentId)
                        .userId(userId)
                        .recipientName(recipientName)
                        .recipientAddress(recipientAddress)
                        .status(ShipmentStatus.CREATED)
                        .weightKg(weight)
                        .dimensionsCm(dimension)
                                .updatedAt(LocalDateTime.now())
                                .description(description)
                        .build());
                resp.sendRedirect("/users/client/shipments");
            } catch (NumberFormatException e){
                req.setAttribute("errors", "Вес должен быть числом.");
                req.getRequestDispatcher("/jsp/editShipment.jsp").forward(req, resp);

            } catch (SQLException e){
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "такого shipment нет");
            }
        }
    }
}
