package ru.itis.repository;

import ru.itis.entity.User;
import ru.itis.entity.enums.UserRole;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepositoryImpl implements UserRepository {

    private DataSource dataSource;
    private static final String SQL_SAVE = """
            insert into users (email, password_hash, full_name, phone, role)
            values (?, ?, ?, ?, ?)
            """;

    private static final String SQL_UPDATE_VIEW = """
            update users set email = ?, full_name = ?,
                             phone = ? where id = ?
            """;

    private static final String SQL_DELETE = """
            delete from users where id = ?
            """;

    private static final String SQL_FIND_BY_ID = """
            select * from users where id = ?
            """;

    private static final String SQL_FIND_BY_EMAIL = """
            select * from users where email = ?
            """;

    private static final String SQL_UPDATE_PASSWORD = """
            update users set password_hash = ? where id = ? returning *
            """;

    private static final String SQL_FIND_ALL = """
    select * from users where role != 'ADMIN'
    """;

    private static final String SQL_FIND_FREE_DRIVERS = """
            SELECT u.*
            FROM users u
            LEFT JOIN routes r ON r.driver_user_id = u.id
            WHERE u.role = 'DRIVER'
              AND EXISTS (
                    SELECT 1 FROM documents d
                    WHERE d.user_id = u.id
                      AND d.description = 'DRIVER_LICENSE'
                    AND d.status = 'APPROVED'
                )
              AND EXISTS (
                    SELECT 1 FROM documents d
                    WHERE d.user_id = u.id
                      AND d.description = 'MEDICAL_CERTIFICATE'
                      AND d.status = 'APPROVED'
                )
            GROUP BY u.id
            HAVING SUM(
                    CASE\s
                        WHEN r.status NOT IN ('COMPLETED', 'CANCELLED') THEN 1\s
                        ELSE 0\s
                    END
                ) = 0;
            """;

    public UserRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public User save(User entity) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(SQL_SAVE, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, entity.getEmail());
            statement.setString(2, entity.getPasswordHash());
            statement.setString(3, entity.getFullName());
            statement.setString(4, entity.getPhone());
            statement.setString(5, entity.getRole().name());
            statement.executeUpdate();

            try (var generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong("id"));
                }
            }
            return entity;
        }
    }

    @Override
    public User update(User entity) throws SQLException {
        try (var connect = dataSource.getConnection();
             var statement = connect.prepareStatement(SQL_UPDATE_VIEW)) {
            statement.setString(1, entity.getEmail());
            statement.setString(2, entity.getFullName());
            statement.setString(3, entity.getPhone());
            statement.setLong(4, entity.getId());
            statement.executeUpdate();
            return entity;
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (var connect = dataSource.getConnection();
             var statement = connect.prepareStatement(SQL_DELETE)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    @Override
    public Optional<User> findById(Long entityId) throws SQLException {
        try (var connect = dataSource.getConnection();
             var statement = connect.prepareStatement(SQL_FIND_BY_ID)) {
            statement.setLong(1, entityId);
            try (var result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(
                            userBuilder(result));
                }
            }
            return Optional.empty();
        }
    }

    @Override
    public List<User> findAll() throws SQLException {
        try (var connect = dataSource.getConnection();
             var statement = connect.prepareStatement(SQL_FIND_ALL)) {
            List<User> users = new ArrayList<>();
            try (var result = statement.executeQuery()) {
                while(result.next()) {
                            users.add(userBuilder(result));
                }
            }
            return users;
        }
    }

    @Override
    public Optional<User> findByEmail(String email) throws SQLException {
        try (var connect = dataSource.getConnection();
             var statement = connect.prepareStatement(SQL_FIND_BY_EMAIL)) {
            statement.setString(1, email);
            try (var result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(
                            userBuilder(result));
                }
            }
            return Optional.empty();
        }
    }

    @Override
    public User updatePassword(Long id, String passwordNew) throws SQLException {
        try (var connect = dataSource.getConnection();
             var statement = connect.prepareStatement(SQL_UPDATE_PASSWORD)) {
            statement.setString(1, passwordNew);
            statement.setLong(2, id);
            try (var result = statement.executeQuery()) {
                if (result.next()) {
                    return userBuilder(result);
                } else {
                    throw new SQLException();
                }
            }
        }
    }

    @Override
    public List<User> findFreeDriversWithDocuments()throws SQLException {
        try(var connect = dataSource.getConnection();
            var stmt = connect.prepareStatement(SQL_FIND_FREE_DRIVERS);
            var result = stmt.executeQuery()){
            List<User> drivers = new ArrayList<>();
            while(result.next()){
                drivers.add(userBuilder(result));
            }
            return drivers;
        }
    }


    private User userBuilder(ResultSet result) throws SQLException {
        return User.builder()
                .id(result.getLong(1))
                .email(result.getString(2))
                .passwordHash(result.getString(3))
                .fullName(result.getString(4))
                .phone(result.getString(5))
                .role(UserRole.valueOf(result.getString(6)))
                .build();
    }
}
