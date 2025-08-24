package com.examly.springapp.dto;

public class LoginResponse {
    private Long id;
    private String username;
    private String role;
    private String token;  // <-- NEW field

    public LoginResponse(Long id, String username, String role, String token) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.token = token;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getToken() { return token; }
}
