package ru.itis.service;

import ru.itis.entity.Document;
import ru.itis.repository.DocumentRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserDocumentsService {
    private DocumentRepository documentRepository;

    public UserDocumentsService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public List<Document> findUserDocuments(Long id) throws SQLException {
        return documentRepository.findUserDocuments(id);
    }

    public boolean isUserDocuments(Long userId, Long documentId) throws SQLException{
        Optional<Document> document = documentRepository.findById(documentId);
        return document.filter(document1 -> document1.getUserId().equals(userId)).isPresent();
    }


}
