package ru.itis.entity;


import lombok.*;
import ru.itis.entity.enums.RouteStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Route {
    private Long id;
    private Long driverId;
    private String departureLocation;
    private String destinationLocation;
    private LocalDateTime plannedDepartureTime;
    private LocalDateTime actualDepartureTime;
    private RouteStatus status;
    private LocalDateTime createdAt;
}
