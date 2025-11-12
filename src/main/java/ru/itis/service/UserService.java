package ru.itis.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.itis.entity.User;
import ru.itis.entity.dto.UserViewDto;
import ru.itis.exception.IllegalUserInformationException;
import ru.itis.exception.IllegalPasswordException;
import ru.itis.repository.UserRepository;
import ru.itis.utils.EmailValidator;
import ru.itis.utils.OtherValidator;

import java.sql.SQLException;
import java.util.NoSuchElementException;

public class UserService {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        passwordEncoder = new BCryptPasswordEncoder();
    }

    public UserViewDto updateUser(UserViewDto user) throws  SQLException{
        if (!EmailValidator.validateEmail(user.email())){
            throw new IllegalUserInformationException("неправильно введен email");
        }
        if (!OtherValidator.isValidFio(user.fullName())){
            throw new IllegalUserInformationException("неправильно введено ФИО");
        }
        if (!OtherValidator.isValidPhone(user.phone())){
            throw new IllegalUserInformationException("неправильно введен номер телефона");
        }


        User userUpdate = userRepository.update(
                User.builder()
                        .id(user.id())
                        .email(user.email())
                        .fullName(user.fullName())
                        .phone(user.phone())
                        .build());
        return new UserViewDto(
                userUpdate.getId(),
                userUpdate.getEmail(),
                userUpdate.getFullName(),
                userUpdate.getPhone());
    }

    public UserViewDto changePassword(Long userId, String passwordOld, String passwordNew)throws SQLException{
        if (passwordNew == null || passwordNew.length() < 3) {
            throw new IllegalPasswordException("Пароль должен содержать минимум 3 символа");
        }
        User user = userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("Пользователь не найден"));
        if (passwordEncoder.matches(passwordOld, user.getPasswordHash())){
            user = userRepository.updatePassword(user.getId(), passwordEncoder.encode(passwordNew));
        }
        else{
            throw new IllegalPasswordException("Неправильный пароль");
        }
        return new UserViewDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone());
    }

    public void deleteUser(String email) throws SQLException{
        User user = userRepository.findByEmail(email).orElseThrow(() -> new NoSuchElementException("Пользователь не найден"));
        userRepository.delete(user.getId());
    }

    public User findUser(Long id) throws SQLException{
        return userRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Пользователь не найден"));
    }

    public User findByEmail(String email) throws SQLException{
        return userRepository.findByEmail(email).orElseThrow(() -> new NoSuchElementException("Пользователь не найден"));
    }

}
