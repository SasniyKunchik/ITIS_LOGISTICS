package ru.itis.service;

import ru.itis.entity.Shipment;
import ru.itis.exception.IllegalLocationException;
import ru.itis.exception.IllegalUserInformationException;
import ru.itis.repository.ShipmentRepository;
import ru.itis.utils.LocationValidator;
import ru.itis.utils.OtherValidator;

import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

public class ShipmentService {
    private ShipmentRepository shipmentRepository;


    public ShipmentService(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    public Shipment createShipment(Shipment shipment)throws SQLException {
        if (!LocationValidator.validateLocation(shipment.getRecipientAddress())) throw new IllegalLocationException("неверный ввод адреса доставки, пример: <Россия, г. Казань, ул. ДУ 18");
        if (!OtherValidator.isValidDimensions(shipment.getDimensionsCm())) throw new IllegalUserInformationException("неправильный ввод габаритов");
        return shipmentRepository.save(shipment);
    }

    public Shipment update(Shipment shipment) throws SQLException {
        return shipmentRepository.update(shipment);
    }

    public void delete(Long id) throws SQLException {
        shipmentRepository.delete(id);
    }

    public Shipment findShipment(Long id) throws SQLException{
        return shipmentRepository.findById(id).orElseThrow(() -> new NoSuchElementException("нету такой отправки"));
    }

    public List<Shipment> findAll() throws SQLException{
        return shipmentRepository.findAll();
    }


}
