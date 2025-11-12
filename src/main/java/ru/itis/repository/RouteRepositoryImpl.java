package ru.itis.repository;

import ru.itis.entity.Document;
import ru.itis.entity.Route;
import ru.itis.entity.enums.RouteStatus;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RouteRepositoryImpl implements RouteRepository {
    private DataSource dataSource;

    private static final String SQL_SAVE_ROUTE = """
            insert into routes (driver_user_id, departure_location, destination_location,
                                planned_departure_time, actual_departure_time)
            VALUES (?, ?, ?, ?, ?) returning *
            """;

    private static final String SQL_UPDATE_ROUTE = """
            update routes set driver_user_id = ?,
                              departure_location = ?,
                              destination_location = ?,
                              planned_departure_time = ?,
                              actual_departure_time = ?,
                              status = ? where id = ? returning *
            """;

    private static final String SQL_DELETE_ROUTE = """
            delete from routes where id = ?
            """;
    private static final String SQL_FIND_BY_ID = """
            select * from routes where id = ?
            """;

    private static final String SQL_FIND_ALL = """
        select * from routes;
        """;

    private static final String SQL_DRIVER_ROUTES = """
            select * from routes where driver_user_id = ?
            """;

    private static final String SQL_FIND_MAX_Route = """
            select max(id) from routes where driver_user_id = ?
            """;

    private static final String SQL_UPDATE_STATUS = """
            update routes set status = ? where id = ?
            """;

    private static final String SQL_FIND_PLANNED_BY_DEST_LOCATION = """
            select * from routes where destination_location  = ? and status = 'PLANNED'
            """;
    private static final String SQL_CONNECT_ROUTE_SHIPMENT = """
            insert into route_shipment (route_id, shipment_id) values (?, ?)
            """;

    private static final String SQL_FIND_BY_STATUS = """
            select * from routes where status = ?
            """;

    private static final String SQL_FIND_BY_LAST_SHIPMENT_LOCATION = """
            SELECT r2.*
                                     FROM routes r2
                                     WHERE r2.departure_location = (
                                         SELECT r1.destination_location
                                         FROM routes r1
                                         JOIN route_shipment rs ON rs.route_id = r1.id
                                         WHERE rs.shipment_id = ?
                                           AND r1.status = 'COMPLETED'
                                         ORDER BY COALESCE(r1.actual_departure_time, r1.planned_departure_time) DESC
                                         LIMIT 1
                                     )
                                     AND r2.status = 'PLANNED'
            """;
    public RouteRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Route save(Route entity) throws SQLException {
        try(var connect = dataSource.getConnection();
            var stmt = connect.prepareStatement(SQL_SAVE_ROUTE)){
            stmt.setLong(1, entity.getDriverId());
            stmt.setString(2, entity.getDepartureLocation());
            stmt.setString(3, entity.getDestinationLocation());
            stmt.setObject(4, entity.getPlannedDepartureTime());
            stmt.setObject(5, entity.getActualDepartureTime());
            try(var result = stmt.executeQuery()){
                if (result.next()){
                    return routeBuilder(result);
                }
                throw new SQLException();
            }
        }
    }

    @Override
    public Route update(Route entity) throws SQLException {
        try(var connect = dataSource.getConnection();
            var stmt = connect.prepareStatement(SQL_UPDATE_ROUTE)){
            stmt.setLong(1, entity.getDriverId());
            stmt.setString(2, entity.getDepartureLocation());
            stmt.setString(3, entity.getDestinationLocation());
            stmt.setObject(4, entity.getPlannedDepartureTime());
            stmt.setObject(5, entity.getActualDepartureTime());
            stmt.setString(6, entity.getStatus().name());
            stmt.setLong(7, entity.getId());
            try(var result = stmt.executeQuery()){
                if (result.next()){
                    return routeBuilder(result);
                }
                throw new SQLException();
            }
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try(var connect = dataSource.getConnection();
            var stmt = connect.prepareStatement(SQL_DELETE_ROUTE)){
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Route> findById(Long entityId) throws SQLException {
        try(var connect = dataSource.getConnection();
            var stmt = connect.prepareStatement(SQL_FIND_BY_ID)){
            stmt.setLong(1, entityId);
            try(var result = stmt.executeQuery()){
                if (result.next()){
                    return Optional.of(routeBuilder(result));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Route> findAll() throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(SQL_FIND_ALL)) {
            List<Route> routeList = new ArrayList<>();
            try (var result = statement.executeQuery()) {
                while (result.next()) {
                    Route route = routeBuilder(result);
                    routeList.add(route);
                }
            }
            return routeList;
        }
    }

    private Route routeBuilder(ResultSet result) throws SQLException {
        return Route
                .builder()
                .id(result.getLong("id"))
                .driverId(result.getLong("driver_user_id"))
                .departureLocation(result.getString("departure_location"))
                .destinationLocation(result.getString("destination_location"))
                .plannedDepartureTime(result.getObject("planned_departure_time", LocalDateTime.class))
                .actualDepartureTime(result.getObject("actual_departure_time", LocalDateTime.class))
                .status(RouteStatus.valueOf(result.getString("status")))
                .createdAt(result.getObject("created_at", LocalDateTime.class))
                .build();
    }

    @Override
    public List<Route> findDriverRoutes(Long id) throws SQLException{
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(SQL_DRIVER_ROUTES)) {
            List<Route> routeList = new ArrayList<>();
            statement.setLong(1, id);
            try (var result = statement.executeQuery()) {
                while (result.next()) {
                    Route route = routeBuilder(result);
                    routeList.add(route);
                }
            }
            return routeList;
        }
    }

    @Override
    public Long findMaxDriverRouteId(Long id) throws SQLException {
        try(var connect = dataSource.getConnection();
            var stmt = connect.prepareStatement(SQL_FIND_MAX_Route)){
            stmt.setLong(1, id);
            try(var result = stmt.executeQuery()){
                if (result.next()){
                    return result.getLong(1);
                }
                return 0L;
            }
        }
    }
    @Override
    public void updateStatus(Connection connection, long routeId, RouteStatus routeStatus) throws SQLException {
        try (var stmt = connection.prepareStatement(SQL_UPDATE_STATUS)) {
            stmt.setString(1, routeStatus.name());
            stmt.setLong(2, routeId);

            int res = stmt.executeUpdate();
            if (res == 0) {
                throw new SQLException("Маршрут с id=" + routeId + " не найден");
            }
        }
    }

    @Override
    public List<Route> findByDestinationLocation(String location) throws SQLException {
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(SQL_FIND_PLANNED_BY_DEST_LOCATION)){
            stmt.setString(1, location);
            List<Route> res = new ArrayList<>();
            try(var result = stmt.executeQuery()){
                while(result.next()){
                    Route route = routeBuilder(result);
                    res.add(route);
                }
            }
            return res;
        }
    }

    @Override
    public void makeRouteShipmentConnect(Long routeId, Long shipmentId) throws SQLException {
        try(var conn = dataSource.getConnection();
            var stmt = conn.prepareStatement(SQL_CONNECT_ROUTE_SHIPMENT)){
            stmt.setLong(1, routeId);
            stmt.setLong(2, shipmentId);
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Route> findByStatus(RouteStatus routeStatus) throws SQLException {
        try(var conn = dataSource.getConnection();
            var stmt = conn.prepareStatement(SQL_FIND_BY_STATUS)){
            stmt.setString(1, routeStatus.name());
            List<Route> arr = new ArrayList<>();
            try(var res = stmt.executeQuery()){
                while(res.next()){
                    arr.add(routeBuilder(res));
                }
            }
            return arr;
        }
    }

    @Override
    public List<Route> findByLastShipmentLocation(Long shipmentId) throws SQLException {
        try(var conn = dataSource.getConnection();
            var stmt = conn.prepareStatement(SQL_FIND_BY_LAST_SHIPMENT_LOCATION)){
            stmt.setLong(1, shipmentId);
            List<Route> arr = new ArrayList<>();
            try(var res = stmt.executeQuery()){
                while(res.next()){
                    arr.add(routeBuilder(res));
                }
            }
            return arr;
        }
    }
}

