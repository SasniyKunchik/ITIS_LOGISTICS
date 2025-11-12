package ru.itis.service;

import ru.itis.entity.Document;
import ru.itis.entity.Route;
import ru.itis.entity.Shipment;
import ru.itis.entity.User;
import ru.itis.entity.enums.DocumentStatus;
import ru.itis.entity.enums.RouteStatus;
import ru.itis.entity.enums.ShipmentStatus;
import ru.itis.entity.enums.UserRole;
import ru.itis.exception.AssigningRouteWithoutShipmentsException;
import ru.itis.exception.IllegalLocationException;
import ru.itis.repository.DocumentRepository;
import ru.itis.repository.RouteRepository;
import ru.itis.repository.ShipmentRepository;
import ru.itis.repository.UserRepository;
import ru.itis.utils.LocationValidator;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class AdminService {

    private UserRepository userRepository;

    private ShipmentRepository shipmentRepository;

    private RouteRepository routeRepository;

    private DocumentRepository documentRepository;

    private DataSource dataSource;

    private NotificationService notificationService;

    public AdminService(UserRepository userRepository,
                        ShipmentRepository shipmentRepository,
                        RouteRepository routeRepository,
                        DocumentRepository documentRepository,
                        NotificationService notificationService,
                        DataSource datasource
                        ) {
        this.userRepository = userRepository;
        this.shipmentRepository = shipmentRepository;
        this.routeRepository = routeRepository;
        this.documentRepository = documentRepository;
        this.notificationService = notificationService;
        this.dataSource = datasource;

    }

    public List<User> getUsersList() throws SQLException {
        return userRepository.findAll();
    }

    public List<Shipment> getShipmentsList() throws SQLException{
        return shipmentRepository.findAll();
    }

    public List<Route> getRoutesList() throws SQLException{
        return routeRepository.findAll();
    }

    public List<Document> getDocumentsList() throws SQLException{
        return documentRepository.findAll();
    }

    public Route addRoute(Route route) throws SQLException{
        if (!LocationValidator.validateLocation(route.getDepartureLocation()) || !LocationValidator.validateLocation(route.getDestinationLocation())) throw new IllegalLocationException(
                "Неправильный ввод местоположения, пример корректного ввода: Россия, г. Москва, ул. Пирогова, 5/А корпус 2 квартира 110");
        return routeRepository.save(route);
    }

    public List<Document> getUnApprovedUserDocs(Long userId) throws SQLException{
        return documentRepository.findUnApprovedUserDocs(userId);
    }

    public List<Document> getUnApprovedShipmentDocs(Long shipmentId) throws SQLException{
        return documentRepository.findUnApprovedShipmentDocs(shipmentId);
    }



    public void updateDocs(Long docId, DocumentStatus documentStatus) throws SQLException{
        documentRepository.updateStatus(docId, documentStatus);
        Document doc = documentRepository.findById(docId).orElseThrow();

        String message = "Ваш документ '" + doc.getDescription() + "' был "
                         + (documentStatus == DocumentStatus.APPROVED ? "одобрен" : "отклонен") + ".";

        notificationService.createNotification(doc.getUserId(), message);
    }

    public void deleteSleepyUser(Long id, UserRole userRole) throws SQLException{
        if (userRole == UserRole.BUSINESS_CLIENT && shipmentRepository.findClientShipments(id).isEmpty()){
            userRepository.delete(id);
        }
        else if (userRole == UserRole.DRIVER && routeRepository.findDriverRoutes(id).isEmpty()){
            userRepository.delete(id);
        }
        else{
            throw new IllegalStateException("этот пользователь действующий");
        }
    }

    public void deleteSleepyShipment(long shipmentId, ShipmentStatus status) throws SQLException {
        if (!(status == ShipmentStatus.IN_TRANSIT)){
            shipmentRepository.delete(shipmentId);
        }
        else{
            throw new IllegalStateException("этот заказ действующий");
        }
    }

    public List<User> findFreeDrivers() throws SQLException{

        return userRepository.findFreeDriversWithDocuments();
    }

    public List<Shipment> getFreeShipments() throws SQLException {
        List<Shipment> result = new ArrayList<>();
        List<Shipment> created = shipmentRepository.findCreatedFreeShipments();
        List<Shipment> inTransit = shipmentRepository.findInTransitFreeShipments();
        result.addAll(created);
        result.addAll(inTransit);
        return result;

    }

    public void assignRouteShipments(Long routeId) throws SQLException {
        try(var connection = dataSource.getConnection()){
            connection.setAutoCommit(false);

            try{
                Route route = routeRepository.findById(routeId)
                        .orElseThrow(() -> new NoSuchElementException("Маршрут с ID " + routeId + " не найден"));

                List<Shipment> shipments = shipmentRepository.findShipmentIdsRouteInConnection(connection, routeId);

                if (shipments.isEmpty()){
                    throw new AssigningRouteWithoutShipmentsException("нельзя запустить отправку заказов без самих заказов");
                }

                routeRepository.updateStatus(connection, routeId, RouteStatus.ACTIVE);

                for (Shipment shipment : shipments){
                    shipmentRepository.updateStatusInConnection(connection, shipment.getId(), ShipmentStatus.IN_TRANSIT);
                }

                String driverMessage = "Ваш маршрут #" + route.getId() + " в " + route.getDestinationLocation() + " был активирован и готов к отправке.";
                notificationService.createNotification(route.getDriverId(), driverMessage);

                for (Shipment shipment : shipments) {
                    String clientMessage = "Ваш заказ #" + shipment.getId() + " начал движение по маршруту.";
                    notificationService.createNotification(shipment.getUserId(), clientMessage);
                }


                connection.commit();

            } catch (SQLException e){
                connection.rollback();
                throw e;
            }
        }
    }

    public void connectRouteShipment(Long routeId, Long shipmentId) throws SQLException {
        routeRepository.makeRouteShipmentConnect(routeId, shipmentId);
    }

    public List<Route> getPlannedRoutesByShipment(Long shipmentId) throws SQLException{
        Shipment shipment = shipmentRepository.findById(shipmentId).orElseThrow(() -> new NoSuchElementException("нет такой отправки"));
        if (shipment.getStatus() == ShipmentStatus.CREATED){
            return routeRepository.findByStatus(RouteStatus.PLANNED);
        }
        else if (shipment.getStatus() == ShipmentStatus.IN_TRANSIT){
            List<Route> list = routeRepository.findByLastShipmentLocation(shipmentId);
            if (list.isEmpty()){
                return routeRepository.findByStatus(RouteStatus.PLANNED);
            }
            else{
                return list;
            }
        }
        else{
            throw new IllegalStateException("некорректный ввод");
        }
    }


}
