package ru.itis.service;

import ru.itis.entity.Document;
import ru.itis.entity.enums.DocumentStatus;
import ru.itis.repository.DocumentRepository;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

public class DocumentService {

    private DocumentRepository documentRepository;
    private final Set<String> requiredClientDocs = Set.of("PASSPORT", "INN");
    private final Set<String> requiredDriverDocs = Set.of("MEDICAL_CERTIFICATE", "DRIVER_LICENSE");

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public Document createDocument(Document document) throws SQLException{
            return documentRepository.save(document);
    }

    public Document updateDocument(Document document) throws  SQLException{
            return documentRepository.update(document);
    }

    public void deleteDocument(Long id) throws SQLException{
            documentRepository.delete(id);

    }

    public Document findDocument(Long id) throws SQLException {
        return documentRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Документ не найден"));
    }

    public List<Document> findAll() throws SQLException{
        return documentRepository.findAll();
    }

    public boolean isClientReadyToMakeShipment(Long id) throws SQLException{
        List<Document> documentList = documentRepository.findUserDocuments(id);
        if (documentList.size() < 2){
            return false;
        }

        List<String> documentTypes = documentList.stream().filter(document -> document.getDocumentStatus().equals(DocumentStatus.APPROVED)).map(Document::getDescription).toList();
        return new HashSet<>(documentTypes).containsAll(requiredClientDocs);
    }

    public boolean isDriverReadyToStart(Long id) throws SQLException{
        List<Document> documentList = documentRepository.findUserDocuments(id);
        if (documentList.size() < 2){
            return false;
        }
        List<String> documentTypes = documentList.stream().filter(document -> document.getDocumentStatus().equals(DocumentStatus.APPROVED)).map(Document::getDescription).toList();
        return new HashSet<>(documentTypes).containsAll(requiredDriverDocs);
    }


}
