package ru.itis.repository;

import ru.itis.entity.Route;
import ru.itis.entity.enums.RouteStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface RouteRepository extends CrudRepository<Route> {
    List<Route> findDriverRoutes(Long id) throws SQLException;

    Long findMaxDriverRouteId(Long id) throws SQLException;

    void updateStatus(Connection connection, long routeId, RouteStatus routeStatus) throws SQLException;

    List<Route> findByDestinationLocation(String location) throws SQLException;

    void makeRouteShipmentConnect(Long routeId, Long shipmentId) throws SQLException;

    List<Route> findByStatus(RouteStatus routeStatus) throws SQLException;

    List<Route> findByLastShipmentLocation(Long shipmentId) throws SQLException;
}
