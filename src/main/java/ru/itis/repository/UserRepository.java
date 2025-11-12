package ru.itis.repository;

import ru.itis.entity.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends CrudRepository<User> {
    Optional<User> findByEmail(String email) throws SQLException;

    User updatePassword(Long id, String passwordNew) throws SQLException;

    List<User> findFreeDriversWithDocuments() throws SQLException;
}
