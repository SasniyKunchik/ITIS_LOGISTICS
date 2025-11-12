package ru.itis.service;

import ru.itis.entity.Shipment;
import ru.itis.entity.enums.ShipmentStatus;
import ru.itis.repository.ShipmentRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ClientShipmentsService {

    private ShipmentRepository shipmentRepository;

    public ClientShipmentsService(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    public List<Shipment> findClientShipments(Long id) throws SQLException {
        return shipmentRepository.findClientShipments(id);
    }

    public boolean isClientShipment(Long userId, Long shipmentId) throws SQLException {
        Optional<Shipment> byId = shipmentRepository.findById(shipmentId);
        return byId.filter(shipment -> userId.equals(shipment.getUserId())).isPresent();
    }
    private List<Shipment> findInTransitClientShipments(Long userId) throws SQLException {
        return shipmentRepository.findClientShipmentsByStatus(userId, ShipmentStatus.IN_TRANSIT);
    }

    public boolean isReadyToDelete(Long userId) throws SQLException {
        return findInTransitClientShipments(userId).isEmpty();
    }

}
