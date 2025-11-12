package ru.itis.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.entity.Route;
import ru.itis.service.RouteService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/users/driver/routes/route/accept")
public class DriverRouteServlet extends HttpServlet {

    private RouteService routeService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        routeService = (RouteService) config.getServletContext().getAttribute("routeService");

    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String routeIdStr = req.getParameter("routeId");
        Long userId = (Long) req.getSession().getAttribute("userId");
        if (!routeIdStr.isEmpty()){

            try{
                long routeId = Long.parseLong(routeIdStr);
                if (routeId <= 0 || !routeService.isDriverRoute(
                        userId, routeId)){
                    throw new NumberFormatException();
                }
                Route route = routeService.findRoute(routeId);
                req.setAttribute("route", route);
                req.getRequestDispatcher("/jsp/routeAccept.jsp").forward(req, resp);
            } catch (NumberFormatException e){
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "неверно введен параметр(должно быть число)");
            } catch (SQLException e){
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "такого route нет");
            }
        }
        else{
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "routeId обязателен");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long currentUserId = (Long) req.getSession().getAttribute("userId");
        String routeIdStr = req.getParameter("routeId");

        if (routeIdStr == null || routeIdStr.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Не указан ID маршрута");
            return;
        }

        try {
            long routeId = Long.parseLong(routeIdStr);
            if (routeId <= 0) {
                throw new NumberFormatException();
             }

            if (!routeService.isDriverRoute(currentUserId, routeId)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Доступ запрещён");
                return;
            }

            routeService.acceptRoute(routeId);

            resp.sendRedirect("/users/driver/routes");

        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Неверный формат ID маршрута");
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось принять маршрут");
        }
    }
}
