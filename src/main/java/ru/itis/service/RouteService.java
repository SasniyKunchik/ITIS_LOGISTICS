package ru.itis.service;

import ru.itis.entity.Route;
import ru.itis.entity.Shipment;
import ru.itis.entity.enums.RouteStatus;
import ru.itis.entity.enums.ShipmentStatus;
import ru.itis.repository.RouteRepository;
import ru.itis.repository.ShipmentRepository;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class RouteService {

    private RouteRepository routeRepository;
    private DataSource dataSource;
    private ShipmentRepository shipmentRepository;
    private NotificationService notificationService;
    public RouteService(RouteRepository routeRepository, DataSource dataSource, ShipmentRepository shipmentRepository, NotificationService notificationService) {
        this.routeRepository = routeRepository;
        this.dataSource = dataSource;
        this.shipmentRepository = shipmentRepository;
        this.notificationService = notificationService;
    }

    public Route createRoute(Route route) throws SQLException {
        return routeRepository.save(route);
    }

    public Route updateRoute(Route route) throws SQLException{
        return routeRepository.update(route);
    }

    public void deleteRoute(Long id) throws SQLException{
        try(var conn = dataSource.getConnection()) {
            try {
                conn.setAutoCommit(false);
                Route route = routeRepository.findById(id).orElseThrow();
                if (route.getStatus() != RouteStatus.ACTIVE){
                    routeRepository.delete(id);
                }
                else{
                    throw new IllegalStateException("маршрут выполняется");
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
            }
        }
    }

    public Route findRoute(Long id) throws SQLException{
        return routeRepository
                .findById(id)
                .orElseThrow(() -> new NoSuchElementException("нету такого маршрута"));
    }

    public List<Route> findAll() throws SQLException{
        return routeRepository.findAll();
    }

    public boolean isDriverRoute(Long id, Long routeId) throws SQLException{
        Optional<Route> byId = routeRepository.findById(routeId);
        return byId.filter(route -> route.getDriverId().equals(id)).isPresent();
    }

    public void acceptRoute(long routeId) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try {
                routeRepository.updateStatus(connection, routeId, RouteStatus.COMPLETED);

                Route route = routeRepository.findById(routeId)
                        .orElseThrow(() -> new NoSuchElementException("Маршрут с ID " + routeId + " не найден"));

                List<Shipment> shipments = shipmentRepository.findShipmentIdsRouteInConnection(connection, routeId);

                String driverMessage = "Вы успешно завершили маршрут #" + route.getId() + " до " + route.getDestinationLocation() + ".";
                notificationService.createNotification(route.getDriverId(), driverMessage);

                for (Shipment shipment : shipments) {
                    if (shipment.getRecipientAddress().equals(route.getDestinationLocation())) {
                        shipmentRepository.updateStatusInConnection(connection, shipment.getId(), ShipmentStatus.DELIVERED);
                        String clientMessage = "Ваш заказ #" + shipment.getId() + " был успешно доставлен по адресу: " + shipment.getRecipientAddress() + ".";
                        notificationService.createNotification(shipment.getUserId(), clientMessage);
                    }
                }
                connection.commit();

            } catch (Exception e) {
                connection.rollback();
                throw new SQLException();
            }
        }
    }
}
