package com.hotel.management.service.impl;

import com.hotel.management.dto.LoginRequest;
import com.hotel.management.dto.LoginResponse;
import com.hotel.management.entity.User;
import com.hotel.management.repository.UserRepository;
import com.hotel.management.security.JwtService;
import com.hotel.management.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("用户名或密码错误"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new LoginResponse(token, user.getRole().name(), user.getUsername());
    }

    @Override
    @Transactional
    public void initDefaultUsers() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
        }

        if (!userRepository.existsByUsername("reception")) {
            User reception = new User();
            reception.setUsername("reception");
            reception.setPassword(passwordEncoder.encode("123456"));
            reception.setRole(User.Role.RECEPTION);
            userRepository.save(reception);
        }
    }
}
