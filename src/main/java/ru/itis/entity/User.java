package ru.itis.entity;

import lombok.*;
import ru.itis.entity.enums.UserRole;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {

    private Long id;

    private String email;

    private String passwordHash;

    private String fullName;

    private String phone;

    private UserRole role;
}
