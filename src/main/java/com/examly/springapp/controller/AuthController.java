package com.examly.springapp.controller;

import com.examly.springapp.dto.*;
import com.examly.springapp.model.Role;
import com.examly.springapp.model.UserAccount;
import com.examly.springapp.repository.UserRepository;
import com.examly.springapp.config.JwtService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    private final JwtService jwtService;

    public AuthController(UserRepository users, JwtService jwtService) {
        this.users = users;
        this.jwtService = jwtService;
    }

    // POST /api/auth/register
    @PostMapping("/register")
    public UserResponse register(@RequestBody @Valid RegisterRequest dto) {
        if (users.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        Role role = Role.from(dto.getRole());

        UserAccount u = new UserAccount();
        u.setUsername(dto.getUsername());
        u.setPassword(dto.getPassword()); // plain (demo)
        u.setRole(role);
        u.setFullName(dto.getFullName());
        u.setEmail(dto.getEmail());
        users.save(u);

        return new UserResponse(u.getId(), u.getUsername(), u.getRole().name(), u.getFullName(), u.getEmail());
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest dto) {
        UserAccount u = users.findByUsername(dto.getUsername())
                .filter(x -> Objects.equals(x.getPassword(), dto.getPassword()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        String token = jwtService.generateToken(
                u.getUsername(),
                java.util.Map.of(
                        "uid", u.getId(),
                        "role", u.getRole().name()
                )
        );

        return new LoginResponse(u.getId(), u.getUsername(), u.getRole().name(), token);
    }
}
