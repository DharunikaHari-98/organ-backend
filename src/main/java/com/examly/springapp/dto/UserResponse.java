package com.examly.springapp.dto;

public class UserResponse {
    private Long id;
    private String username;
    private String role;
    private String fullName;
    private String email;

    public UserResponse(Long id, String username, String role, String fullName, String email) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
}
