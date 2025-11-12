package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Document;
import ru.itis.entity.enums.DocumentStatus;
import ru.itis.service.AdminService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/shipments/documents")
public class AdminShipmentDocsServlet extends HttpServlet {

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
            List<Document> docs = adminService.getUnApprovedShipmentDocs(shipmentId);
            req.setAttribute("docs", docs);
            req.getRequestDispatcher("/jsp/adminShipmentDocs.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Некорректный идентификатор отправки");
        }   catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "некоректные данные");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long docId = Long.parseLong(req.getParameter("docId"));
        Long shipmentId = Long.parseLong(req.getParameter("shipmentId"));
        DocumentStatus documentStatus = DocumentStatus.valueOf(req.getParameter("status"));
        try {
            adminService.updateDocs(docId, documentStatus);
            resp.sendRedirect("/admin/shipments/documents?shipmentId="+shipmentId);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка на сервере");
        }
    }
}
