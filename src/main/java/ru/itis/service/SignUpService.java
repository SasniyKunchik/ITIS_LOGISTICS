package ru.itis.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.itis.entity.User;
import ru.itis.entity.dto.UserSignUpDto;
import ru.itis.entity.dto.UserViewDto;
import ru.itis.exception.IllegalUserInformationException;
import ru.itis.repository.UserRepository;
import ru.itis.utils.EmailValidator;
import ru.itis.utils.OtherValidator;

import java.sql.SQLException;

public class SignUpService {
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    public SignUpService(UserRepository userRepository) {
        this.userRepository = userRepository;
        passwordEncoder = new BCryptPasswordEncoder();
    }


    public UserViewDto createUser(UserSignUpDto userSignUpDto) throws SQLException {
        if (!EmailValidator.validateEmail(userSignUpDto.email())){
            throw new IllegalUserInformationException("неправильно введен email");
        }
        if (!OtherValidator.isValidFio(userSignUpDto.fullName())){
            throw new IllegalUserInformationException("неправильно введен ФИО");
        }
        User user = userRepository.save(
                User.builder()
                        .email(userSignUpDto.email())
                        .passwordHash(passwordEncoder.encode(userSignUpDto.password()))
                        .fullName(userSignUpDto.fullName())
                        .role(userSignUpDto.role())
                        .build());
        return new UserViewDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone());

    }
}
