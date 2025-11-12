package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Shipment;
import ru.itis.service.ClientShipmentsService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/users/client/shipments")
public class ClientShipmentsServlet extends HttpServlet {

    private ClientShipmentsService clientShipmentsService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        clientShipmentsService = (ClientShipmentsService)
                config.getServletContext().getAttribute("clientShipmentsService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getSession().getAttribute("isNotReady") != null){
            req.setAttribute("isNotReady", "нету нужных документов(паспорт, инн для оформления поставок)");
            req.getSession().removeAttribute("isNotReady");
        }
        try {
            List<Shipment> clientShipments = clientShipmentsService.findClientShipments((Long) req.getSession().getAttribute("userId"));
            req.setAttribute("clientShipments", clientShipments);
            req.getRequestDispatcher("/jsp/clientShipments.jsp").forward(req, resp);

        } catch (SQLException e) {
            req.getRequestDispatcher("/jsp/errors/500.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        super.doPost(req, resp);
    }
}
