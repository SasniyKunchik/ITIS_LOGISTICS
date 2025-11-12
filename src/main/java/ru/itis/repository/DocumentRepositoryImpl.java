package ru.itis.repository;

import ru.itis.entity.Document;
import ru.itis.entity.enums.DocumentStatus;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DocumentRepositoryImpl implements DocumentRepository {

    private DataSource dataSource;
    private static final String SQL_SAVE_DOCUMENT = """
                                                           insert into documents
                                                           (user_id, shipment_id, file_name,
                                                           stored_file_path, mime_type, description, uploaded_at) VALUES (?, ?, ?, ?, ?, ?, ?)""";

    private static final String SQL_UPDATE_DOCUMENT = """
                                                        update documents set user_id = ?, shipment_id = ?,
                                                        file_name = ?, stored_file_path = ?, mime_type = ?,
                                                        uploaded_at = ?, description = ? where id = ?""";

    private static final String SQL_DELETE_DOCUMENT = """
                                                         delete from documents where id = ?
                                                         """;

    private static final String SQL_FIND_BY_ID = """
                                                    select * from documents where id = ?
                                                    """;
    private static final String SQL_FIND_ALL = """
            select * from documents
            """;

    private static final String SQL_FIND_USER_DOCUMENTS = """
            select * from documents where user_id = ?
            """;
    private static final String SQL_FIND_SHIPMENT_DOCUMENTS = """
            select * from documents where shipment_id = ?
            """;

    private static final String SQL_FIND_UNAPPROVED_USER_DOCS = """
            select * from documents where user_id = ? and status = 'PENDING'
            """;

    private static final String SQL_FIND_UNAPPROVED_SHIPMENT_DOCS = """
            select * from documents where shipment_id = ? and status = 'PENDING'
            """;

    private static final String SQL_UPDATE_STATUS = """
        update documents set status = ? where id = ?
    """;

    public DocumentRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Document save(Document entity) throws SQLException {
        try(var connection = dataSource.getConnection();
            var statement = connection.prepareStatement(SQL_SAVE_DOCUMENT, Statement.RETURN_GENERATED_KEYS)){
            statement.setLong(1, entity.getUserId());
            statement.setObject(2, entity.getShipmentId(), Types.BIGINT);
            statement.setString(3, entity.getFileName());
            statement.setString(4, entity.getStoredFilePath());
            statement.setString(5, entity.getMimeType());
            statement.setString(6, entity.getDescription());
            statement.setObject(7, LocalDateTime.now());
            statement.executeUpdate();

            try (var generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong("id"));
                }
            }
        }
        return entity;
    }

    @Override
    public Document update(Document entity) throws SQLException {
        try(var connection = dataSource.getConnection();
            var statement = connection.prepareStatement(SQL_UPDATE_DOCUMENT)){
            statement.setLong(1, entity.getUserId());
            statement.setObject(2, entity.getShipmentId(), Types.BIGINT);
            statement.setString(3, entity.getFileName());
            statement.setString(4, entity.getStoredFilePath());
            statement.setString(5, entity.getMimeType());
            statement.setObject(6, entity.getUploadedAt());
            statement.setString(7, entity.getDescription());
            statement.setLong(8, entity.getId());
            statement.executeUpdate();

        }
        return entity;
    }

    @Override
    public void delete(Long id) throws SQLException {
        try(var connection = dataSource.getConnection();
        var statement = connection.prepareStatement(SQL_DELETE_DOCUMENT)){
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    @Override
    public Optional<Document> findById(Long entityId) throws SQLException {
        try(var connection = dataSource.getConnection();
            var statement = connection.prepareStatement(SQL_FIND_BY_ID)){
            statement.setLong(1, entityId);
            try (var resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(documentBuilder(resultSet));
                }
            }
            return Optional.empty();
        }
    }


    @Override
    public List<Document> findAll() throws SQLException {
        try(var connection = dataSource.getConnection();
            var statement = connection.prepareStatement(SQL_FIND_ALL)){
            List<Document> documentList = new ArrayList<>();
            try (var resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Document document = documentBuilder(resultSet);
                    documentList.add(document);
                }
            }
            return documentList;
        }
    }

    @Override
    public List<Document> findUserDocuments(Long id) throws SQLException {
        try(var connection = dataSource.getConnection();
            var statement = connection.prepareStatement(SQL_FIND_USER_DOCUMENTS)){
            statement.setLong(1, id);
            List<Document> documentList = new ArrayList<>();
            try (var resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Document document = documentBuilder(resultSet);
                    documentList.add(document);
                }
            }
            return documentList;
        }
    }
    public Document documentBuilder(ResultSet resultSet) throws SQLException {
        Long shipmentId = resultSet.getLong(3);
        if (resultSet.wasNull()) {
            shipmentId = null;
        }

        return Document.builder()
                .id(resultSet.getLong(1))
                .userId(resultSet.getLong(2))
                .shipmentId(shipmentId)
                .fileName(resultSet.getString(4))
                .storedFilePath(resultSet.getString(5))
                .mimeType(resultSet.getString(6))
                .uploadedAt(resultSet.getObject(7, LocalDateTime.class))
                .description(resultSet.getString(8))
                .documentStatus(DocumentStatus.valueOf(resultSet.getString(9)))
                .build();
    }

    @Override
    public List<Document> findShipmentDocuments(Long id) throws SQLException {
        try(var connection = dataSource.getConnection();
            var statement = connection.prepareStatement(SQL_FIND_SHIPMENT_DOCUMENTS)){
            statement.setLong(1, id);
            List<Document> documentList = new ArrayList<>();
            try (var resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Document document = documentBuilder(resultSet);
                    documentList.add(document);
                }
            }
            return documentList;
        }
    }

    @Override
    public List<Document> findUnApprovedUserDocs(Long userId) throws SQLException {
        try(var conn = dataSource.getConnection();
            var stmt = conn.prepareStatement(SQL_FIND_UNAPPROVED_USER_DOCS)){
            stmt.setLong(1, userId);
            List<Document> res = new ArrayList<>();
            try(var resultSet = stmt.executeQuery()){
                while(resultSet.next()){
                    Document document = documentBuilder(resultSet);
                    res.add(document);
                }
            }
            return res;
        }
    }

    @Override
    public List<Document> findUnApprovedShipmentDocs(Long shipmentId) throws SQLException {
        try(var conn = dataSource.getConnection();
            var stmt = conn.prepareStatement(SQL_FIND_UNAPPROVED_SHIPMENT_DOCS)){
            stmt.setLong(1, shipmentId);
            List<Document> res = new ArrayList<>();
            try(var resultSet = stmt.executeQuery()){
                while(resultSet.next()){
                    Document document = documentBuilder(resultSet);
                    res.add(document);
                }
            }
            return res;
        }
    }

    @Override
    public void updateStatus(Long docId, DocumentStatus documentStatus) throws SQLException {
        try(var conn = dataSource.getConnection();
            var stmt = conn.prepareStatement(SQL_UPDATE_STATUS)){
            stmt.setString(1, documentStatus.name());
            stmt.setLong(2, docId);
            stmt.executeUpdate();
        }
    }


}
