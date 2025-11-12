package ru.itis.repository;

import ru.itis.entity.Shipment;
import ru.itis.entity.enums.ShipmentStatus;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ShipmentRepositoryImpl implements ShipmentRepository {
    private DataSource dataSource;

    private static final String SQL_SAVE_SHIPMENT = """
            insert into shipments(sender_user_id,
                                  recipient_name,
                                  recipient_address,
                                  weight_kg, dimensions_cm, description)
            VALUES (?, ?, ?, ?, ?, ?) returning *
            """;

    private static final String SQL_UPDATE_SHIPMENT = """
            update shipments set recipient_name = ?,
                                 recipient_address = ?, status = ?, weight_kg = ?,
                                 dimensions_cm = ?, updated_at = ?, description = ? where id = ? returning *
            """;

    private static final String SQL_DELETE_SHIPMENT = """
            delete from shipments where id = ?
            """;
    private static final String SQL_FIND_BY_ID = """
            select * from shipments where id = ?
            """;
    
    private static final String SQL_FIND_ALL = """
            select * from shipments
            """;
    
    private static final String SQL_FIND_CLIENT_SHIPMENTS = """
            select * from shipments where sender_user_id = ?
            """;
    private static final String SQL_FIND_MAX_ID_BY_USERID = """
            select max(id) from shipments where sender_user_id = ?
            """;

    private static final String SQL_FIND_SHIPMENTS_BY_ROUTE = """
            select * from shipments s join public.route_shipment rs on s.id = rs.shipment_id where rs.route_id = ?
            """;
    private static final String SQL_UPDATE_STATUS = """
            update shipments set status = ? where id = ?
            """;
    private static final String SQL_FIND_CREATED_FREE_STATUS = """
            SELECT *
            FROM shipments s
            WHERE s.status = 'CREATED'
              AND s.id NOT IN (
                    SELECT rs.shipment_id
                    FROM route_shipment rs
                )
            """;
    private static final String SQL_FIND_INTRANSIT_FREE_SHIPMENT = """
            select * from shipments s
                     where s.status = 'IN_TRANSIT'
            and s.id not in
                (select rs.shipment_id from route_shipment rs
                    join public.routes r on rs.route_id = r.id
                                       where r.status in ('ACTIVE', 'PLANNED'))
            """;

    private static final String SQL_DELETE_SHIPMENTS_BY_ROUTE_ID = """
            delete from shipments s where s.id in (select * from route_shipment where route_id = ?)""";

    private static final String SQL_FIND_SHIPMENTS_BY_STATUS = """
    select * from shipments where status = ?
    """;
    public ShipmentRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Shipment save(Shipment entity) throws SQLException {
        try(var connection = dataSource.getConnection();
            var stmt = connection.prepareStatement(SQL_SAVE_SHIPMENT)){
            stmt.setLong(1, entity.getUserId());
            stmt.setString(2, entity.getRecipientName());
            stmt.setString(3, entity.getRecipientAddress());
            stmt.setDouble(4, entity.getWeightKg());
            stmt.setString(5, entity.getDimensionsCm());
            stmt.setString(6, entity.getDescription());
            try(var res = stmt.executeQuery()){
                if(res.next()){
                    return shipmentBuilder(res);
                }
                throw new SQLException();
            }
        }
    }

    @Override
    public Shipment update(Shipment entity) throws SQLException {
        try(var connection = dataSource.getConnection();
            var stmt = connection.prepareStatement(SQL_UPDATE_SHIPMENT)){
            stmt.setString(1, entity.getRecipientName());
            stmt.setString(2, entity.getRecipientAddress());
            stmt.setString(3, entity.getStatus().name());
            stmt.setDouble(4, entity.getWeightKg());
            stmt.setString(5, entity.getDimensionsCm());
            stmt.setObject(6, entity.getUpdatedAt());
            stmt.setString(7, entity.getDescription());
            stmt.setLong(8, entity.getId());
            try(var res = stmt.executeQuery()){
                if(res.next()){
                    return shipmentBuilder(res);
                }
                throw new SQLException();
            }
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try(var connection = dataSource.getConnection();
            var stmt = connection.prepareStatement(SQL_DELETE_SHIPMENT)){
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Shipment> findById(Long entityId) throws SQLException {
        try(var connection = dataSource.getConnection();
            var stmt = connection.prepareStatement(SQL_FIND_BY_ID)){
            stmt.setLong(1, entityId);
            try(var res = stmt.executeQuery()){
                if(res.next()){
                    return Optional.of(shipmentBuilder(res));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Shipment> findAll() throws SQLException {
        try(var connection = dataSource.getConnection();
            var stmt = connection.prepareStatement(SQL_FIND_ALL)){
            List<Shipment> shipments = new ArrayList<>();
            try(var res = stmt.executeQuery()){
                while(res.next()){
                    Shipment shipment = (shipmentBuilder(res));
                    shipments.add(shipment);
                }
                return shipments;
            }
        }
    }

    private Shipment shipmentBuilder(ResultSet res) throws SQLException {
        return Shipment
                .builder()
                .id(res.getLong(1))
                .userId(res.getLong(2))
                .recipientName(res.getString(3))
                .recipientAddress(res.getString(4))
                .status(ShipmentStatus.valueOf(res.getString(5)))
                .weightKg(res.getDouble(6))
                .dimensionsCm(res.getString(7))
                .createdAt(res.getObject(8, LocalDateTime.class))
                .updatedAt(res.getObject(9, LocalDateTime.class))
                .description(res.getString(10))
                .build();
    }

    @Override
    public List<Shipment> findClientShipments(Long id) throws SQLException {
        try(var connection = dataSource.getConnection();
            var stmt = connection.prepareStatement(SQL_FIND_CLIENT_SHIPMENTS)){
            List<Shipment> shipments = new ArrayList<>();
            stmt.setLong(1, id);
            try(var res = stmt.executeQuery()){
                while(res.next()){
                    Shipment shipment = (shipmentBuilder(res));
                    shipments.add(shipment);
                }
                return shipments;
            }
        }
    }

    @Override
    public Long findMaxShipmentId(Long userId) throws SQLException {
        try(var connection = dataSource.getConnection();
            var stmt = connection.prepareStatement(SQL_FIND_MAX_ID_BY_USERID)){
            stmt.setLong(1, userId);
            try(var res = stmt.executeQuery()){
                if (res.next()){
                    return res.getLong(1);
                }
                return 0L;
            }
        }
    }

    @Override
    public List<Shipment> findShipmentIdsRouteInConnection(Connection connection, long routeId) throws SQLException{
        try(var stmt = connection.prepareStatement(SQL_FIND_SHIPMENTS_BY_ROUTE)){
            stmt.setLong(1, routeId);
            List<Shipment> list = new ArrayList<>();
            try(var res = stmt.executeQuery()){
                while (res.next()){
                    list.add(shipmentBuilder(res));
                }
            }
            return list;
        }
    }

    @Override
    public void updateStatusInConnection(Connection connection, Long shipmentId, ShipmentStatus shipmentStatus) throws SQLException {
        try(var stmt = connection.prepareStatement(SQL_UPDATE_STATUS)){
            stmt.setString(1, shipmentStatus.name());
            stmt.setLong(2, shipmentId);
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Shipment> findCreatedFreeShipments() throws SQLException {
        try(var conn = dataSource.getConnection();
            var stmt = conn.prepareStatement(SQL_FIND_CREATED_FREE_STATUS)){
            List<Shipment> res = new ArrayList<>();
            try(var result = stmt.executeQuery()){
                while (result.next()){
                    res.add(shipmentBuilder(result));
                }
            }
            return res;
        }
    }

    @Override
    public List<Shipment> findInTransitFreeShipments() throws SQLException {
        try(var conn = dataSource.getConnection();
            var stmt = conn.prepareStatement(SQL_FIND_INTRANSIT_FREE_SHIPMENT);
            var result = stmt.executeQuery()){
            List<Shipment> res = new ArrayList<>();
            while(result.next()){
                res.add(shipmentBuilder(result));
            }
            return res;
        }
    }

    @Override
    public void deleteShipmentsByRouteId(Long id) throws SQLException {
        try(var conn = dataSource.getConnection();
            var stmt = conn.prepareStatement(SQL_DELETE_SHIPMENTS_BY_ROUTE_ID)){
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Shipment> findClientShipmentsByStatus(Long id, ShipmentStatus shipmentStatus) throws SQLException {
        try(var conn = dataSource.getConnection();
            var stmt = conn.prepareStatement(SQL_FIND_SHIPMENTS_BY_STATUS);
            ){
            stmt.setString(1, shipmentStatus.name());
            List<Shipment> res = new ArrayList<>();
            var result = stmt.executeQuery();
            while(result.next()){
                res.add(shipmentBuilder(result));
            }
            return res;
        }
    }
}
