package ru.itis.repository;

import ru.itis.entity.Notification;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NotificationRepositoryImpl implements NotificationRepository {

    private final DataSource dataSource;

    private static final String SQL_SAVE_NOTIFICATION = "INSERT INTO notifications(user_id, message, is_read, created_at) VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE_NOTIFICATION = "UPDATE notifications SET user_id = ?, message = ?, is_read = ?, created_at = ? WHERE id = ?";

    private static final String SQL_DELETE_NOTIFICATION = "DELETE FROM notifications WHERE id = ?";

    private static final String SQL_FIND_BY_ID = "SELECT id, user_id, message, is_read, created_at FROM notifications WHERE id = ?";

    private static final String SQL_FIND_ALL = "SELECT id, user_id, message, is_read, created_at FROM notifications ORDER BY created_at DESC";

    private static final String SQL_FIND_BY_USER_ID = "SELECT id, user_id, message, is_read, created_at FROM notifications WHERE user_id = ? ORDER BY created_at DESC";


    public NotificationRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private final RowMapper<Notification> notificationRowMapper = rs -> Notification.builder()
            .id(rs.getLong("id"))
            .userId(rs.getLong("user_id"))
            .message(rs.getString("message"))
            .isRead(rs.getBoolean("is_read"))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .build();


    @Override
    public Notification save(Notification entity) throws SQLException {
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(SQL_SAVE_NOTIFICATION, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, entity.getUserId());
            stmt.setString(2, entity.getMessage());
            stmt.setBoolean(3, entity.isRead());
            stmt.setTimestamp(4, Timestamp.valueOf(entity.getCreatedAt()));

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException();
                }
            }
        }
        return entity;
    }

    @Override
    public Notification update(Notification entity) throws SQLException {
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(SQL_UPDATE_NOTIFICATION)) {

            stmt.setLong(1, entity.getUserId());
            stmt.setString(2, entity.getMessage());
            stmt.setBoolean(3, entity.isRead());
            stmt.setTimestamp(4, Timestamp.valueOf(entity.getCreatedAt()));
            stmt.setLong(5, entity.getId());

            stmt.executeUpdate();
        }
        return entity;
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(SQL_DELETE_NOTIFICATION)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Notification> findById(Long id) throws SQLException {
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(SQL_FIND_BY_ID)) {
            stmt.setLong(1, id);

            try (var rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(notificationRowMapper.mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Notification> findAll() throws SQLException {
        List<Notification> notifications = new ArrayList<>();
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(SQL_FIND_ALL);
             var rs = stmt.executeQuery()) {

            while (rs.next()) {
                notifications.add(notificationRowMapper.mapRow(rs));
            }
        }
        return notifications;
    }

    @Override
    public List<Notification> findByUserId(Long userId) throws SQLException {
        List<Notification> notifications = new ArrayList<>();
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(SQL_FIND_BY_USER_ID)) {
            stmt.setLong(1, userId);

            try (var rs = stmt.executeQuery()) {
                while (rs.next()) {
                    notifications.add(notificationRowMapper.mapRow(rs));
                }
            }
        }
        return notifications;
    }

    @FunctionalInterface
    private interface RowMapper<T> {
        T mapRow(ResultSet rs) throws SQLException;
    }
}
