package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Shipment;
import ru.itis.service.ClientShipmentsService;
import ru.itis.service.DocumentService;
import ru.itis.service.UserDocumentsService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/users/user/documents")
public class UserDocumentsServlet extends HttpServlet {

    private UserDocumentsService userDocumentsService;
    private ClientShipmentsService clientShipmentsService;
    private DocumentService documentService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        userDocumentsService = (UserDocumentsService) config.getServletContext().getAttribute("userDocumentsService");
        clientShipmentsService = (ClientShipmentsService) config.getServletContext().getAttribute("clientShipmentsService");
        documentService = (DocumentService) config.getServletContext().getAttribute("documentService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Long userId = (Long) req.getSession().getAttribute("userId");
            req.setAttribute("userDocuments", userDocumentsService.findUserDocuments(userId));

            if (clientShipmentsService.isReadyToDelete(userId)){
                req.setAttribute("canDelete", true);
            }
            req.getRequestDispatcher("/jsp/documents.jsp").forward(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка на сервере");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long docId = Long.parseLong(req.getParameter("docId"));
        try {
            documentService.deleteDocument(docId);
            resp.sendRedirect("/users/user/documents");
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "ошибка на сервере");
        }
    }
}
