package ru.itis.repository;

import ru.itis.entity.Notification;

import java.sql.SQLException;
import java.util.List;

public interface NotificationRepository extends CrudRepository<Notification> {


    List<Notification> findByUserId(Long userId) throws SQLException;
}
