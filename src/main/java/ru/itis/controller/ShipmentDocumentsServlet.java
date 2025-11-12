package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import ru.itis.entity.Document;
import ru.itis.service.ClientShipmentsService;
import ru.itis.service.ShipmentDocumentsService;
import ru.itis.service.ShipmentService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/shipments/shipment/documents")
public class ShipmentDocumentsServlet extends HttpServlet {

    private ShipmentDocumentsService shipmentDocumentsService;
    private ClientShipmentsService clientShipmentsService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        shipmentDocumentsService = (ShipmentDocumentsService) config.getServletContext().getAttribute("shipmentDocumentsService");
        clientShipmentsService = (ClientShipmentsService) config.getServletContext().getAttribute("clientShipmentsService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String shipmentIdStr = req.getParameter("shipmentId");
        Long userId = (Long) req.getSession().getAttribute("userId");
        long shipmentId;
        if (!shipmentIdStr.isEmpty()){

            try{
                shipmentId = Long.parseLong(shipmentIdStr);
                if (shipmentId < 0 || !clientShipmentsService.isClientShipment(userId, shipmentId)){
                    throw new NumberFormatException();
                }
                List<Document> documentList = shipmentDocumentsService.findShipmentDocuments(shipmentId);
                req.setAttribute("userDocuments", documentList);
                req.setAttribute("shipmentId", shipmentId);
                req.getRequestDispatcher("/jsp/documents.jsp").forward(req, resp);
            } catch (NumberFormatException e){
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "неверно введен параметр(должно быть число)");
            } catch (SQLException e){
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "такого shipment нет");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        super.doPost(req, resp);
    }
}
