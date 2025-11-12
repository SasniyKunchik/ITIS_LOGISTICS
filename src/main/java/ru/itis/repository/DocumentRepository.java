package ru.itis.repository;

import ru.itis.entity.Document;
import ru.itis.entity.enums.DocumentStatus;

import java.sql.SQLException;
import java.util.List;

public interface DocumentRepository extends CrudRepository<Document> {

    List<Document> findUserDocuments(Long id) throws SQLException;

    List<Document> findShipmentDocuments(Long id) throws SQLException;

    List<Document> findUnApprovedUserDocs(Long userId) throws SQLException;

    List<Document> findUnApprovedShipmentDocs(Long shipmentId) throws SQLException;

    void updateStatus(Long docId, DocumentStatus documentStatus) throws SQLException;


}
