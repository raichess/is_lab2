package com.raichess.service;

import com.raichess.error.ApiException;
import com.raichess.model.Role;
import com.raichess.model.User;
import com.raichess.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User create(String username, String password, Role role) {
        if (username == null || username.isBlank()) {
            throw new ApiException(400, "Логин не может быть пустым");
        }
        if (password == null || password.isBlank()) {
            throw new ApiException(400, "Пароль не может быть пустым");
        }
        if (role == null) {
            throw new ApiException(400, "Укажите роль пользователя");
        }
        if (userRepository.findByUsername(username).isPresent()) {
            throw new ApiException(409, "Пользователь с таким логином уже существует");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);

        return userRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
        return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }
}
