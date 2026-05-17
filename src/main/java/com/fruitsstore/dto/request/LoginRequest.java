package com.fruitsstore.dto.request;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {
//admin : admin@fruitsstore.com admin123
//customer : rahim@gmail.com   rahim123
//ahona@gmail.com      ahona123
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    public LoginRequest() {}

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}