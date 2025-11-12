package ru.itis.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.itis.entity.User;
import ru.itis.entity.dto.UserSignInDto;
import ru.itis.exception.IllegalUserInformationException;
import ru.itis.exception.IllegalPasswordException;
import ru.itis.repository.UserRepository;
import ru.itis.utils.EmailValidator;

import java.sql.SQLException;
import java.util.NoSuchElementException;

public class SignInService {
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    public SignInService(UserRepository userRepository) {
        this.userRepository = userRepository;
        passwordEncoder = new BCryptPasswordEncoder();
    }


    public User signInUser(UserSignInDto userSignInDto) throws SQLException {
        if (!EmailValidator.validateEmail(userSignInDto.email())){
            throw new IllegalUserInformationException("неправильно введен email");
        }
        User user = userRepository.findByEmail(userSignInDto.email())
                .orElseThrow(() -> new NoSuchElementException("такого пользователя нет"));
        if (!passwordEncoder.matches(userSignInDto.password(), user.getPasswordHash())){
            throw new IllegalPasswordException("неправильный пароль");
        }
        return user;
    }

}
