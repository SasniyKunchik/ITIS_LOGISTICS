package ru.itis.service;

import ru.itis.entity.Document;
import ru.itis.repository.DocumentRepository;

import java.sql.SQLException;
import java.util.List;

public class ShipmentDocumentsService {

    private DocumentRepository documentRepository;

    public ShipmentDocumentsService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public List<Document> findShipmentDocuments(Long id) throws SQLException {
        return documentRepository.findShipmentDocuments(id);
    }
}
