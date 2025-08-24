package com.examly.springapp.controller;

import com.examly.springapp.config.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/demo")
public class DemoAuthController {

    private final JwtService jwtService;

    public DemoAuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @GetMapping("/verify")
    public Map<String, Object> verify(@RequestHeader(value = "Authorization", required = false) String auth) {
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing Bearer token");
        }
        String token = auth.substring("Bearer ".length());
        try {
            Jws<Claims> jws = jwtService.parseToken(token);
            Claims c = jws.getBody();
            return Map.of(
                    "valid", true,
                    "subject", c.getSubject(),
                    "uid", c.get("uid"),
                    "role", c.get("role"),
                    "issuedAt", c.getIssuedAt(),
                    "expiresAt", c.getExpiration()
            );
        } catch (JwtException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid/expired token");
        }
    }
}
