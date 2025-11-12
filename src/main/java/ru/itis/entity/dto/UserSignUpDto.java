package ru.itis.entity.dto;

import ru.itis.entity.enums.UserRole;

public record UserSignUpDto(String email, String password, UserRole role, String fullName) {}
