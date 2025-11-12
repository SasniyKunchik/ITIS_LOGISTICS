package ru.itis.repository;

import ru.itis.entity.Shipment;
import ru.itis.entity.enums.ShipmentStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface ShipmentRepository extends CrudRepository<Shipment> {
    List<Shipment> findClientShipments(Long id) throws SQLException;

    Long findMaxShipmentId(Long userId) throws SQLException;

    List<Shipment> findShipmentIdsRouteInConnection(Connection connection, long routeId) throws SQLException;

    void updateStatusInConnection(Connection connection, Long shipmentId, ShipmentStatus shipmentStatus) throws SQLException;

    List<Shipment> findCreatedFreeShipments() throws SQLException;

    List<Shipment> findInTransitFreeShipments() throws SQLException;

    void deleteShipmentsByRouteId(Long id) throws SQLException;

    List<Shipment> findClientShipmentsByStatus(Long id, ShipmentStatus shipmentStatus) throws SQLException;
}
