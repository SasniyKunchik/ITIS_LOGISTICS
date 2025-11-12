package ru.itis.entity;

import lombok.*;
import ru.itis.entity.enums.ShipmentStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Shipment {

    private Long id;

    private Long userId;

    private String recipientName;

    private String recipientAddress;

    private ShipmentStatus status;

    private Double weightKg;

    private String dimensionsCm;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String description;
}
