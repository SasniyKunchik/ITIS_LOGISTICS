package ru.itis.entity;

import lombok.*;
import ru.itis.entity.enums.DocumentStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document {

    private Long id;
    private Long userId;
    private Long shipmentId;
    private String fileName;
    private String storedFilePath;
    private String mimeType;
    private LocalDateTime uploadedAt;
    private String description;
    private DocumentStatus documentStatus;
}
