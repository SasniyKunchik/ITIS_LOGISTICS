package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Document;
import ru.itis.service.ClientShipmentsService;
import ru.itis.service.DocumentService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/documents/document/create")
public class CreateDocumentServlet extends HttpServlet {

    private DocumentService documentService;
    private ClientShipmentsService clientShipmentsService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        documentService = (DocumentService) config.getServletContext().getAttribute("documentService");
        clientShipmentsService = (ClientShipmentsService) config.getServletContext().getAttribute("clientShipmentsService");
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
            } catch (NumberFormatException e){
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "неверно введен параметр(должно быть число)");
                return;
            } catch (SQLException e){
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "такого shipment нет");
                return;
            }
        }
        if (shipmentId != null) req.setAttribute("shipmentId", shipmentId);
        req.getRequestDispatcher("/jsp/createDocument.jsp").forward(req, resp);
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
            } catch (NumberFormatException e){
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "неверно введен параметр(должно быть число)");
                return;
            } catch (SQLException e){
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "такого shipment нет");
                return;
            }
        }
        String fileName = req.getParameter("fileName");
        String storedFilePath = req.getParameter("storedFilePath");
        String mimeType = req.getParameter("mimeType");
        String description = (req.getParameter("description"));
        try {
            documentService.createDocument(Document
                    .builder()
                            .userId(userId)
                            .shipmentId(shipmentId)
                            .fileName(fileName)
                            .storedFilePath(storedFilePath)
                            .mimeType(mimeType)
                            .description(description)
                    .build());
            if (shipmentId != null){
                resp.sendRedirect("/shipments/shipment/documents?shipmentId=" + shipmentId);
            }
            else{
                resp.sendRedirect("/users/user/documents");
            }
        } catch (SQLException e) {
            req.setAttribute("errors", "неверно заполненные данные");
            req.getRequestDispatcher("/jsp/createDocument.jsp").forward(req, resp);
        }
    }
}
