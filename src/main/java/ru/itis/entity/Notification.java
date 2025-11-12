package ru.itis.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    private Long id;

    private Long userId;

    private String message;

    private boolean isRead;

    private LocalDateTime createdAt;
}