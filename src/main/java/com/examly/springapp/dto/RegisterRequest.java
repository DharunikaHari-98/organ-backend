package com.examly.springapp.dto;

import jakarta.validation.constraints.*;

public class RegisterRequest {
    @NotBlank @Size(min=3, max=100)
    private String username;
    @NotBlank @Size(min=3, max=100)
    private String password;
    @NotBlank
    private String role; // ADMIN/HOSPITAL/ORGAN_BANK/DONOR
    @NotBlank @Size(min=2, max=150)
    private String fullName;
    @Email
    private String email;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
