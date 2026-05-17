package com.fruitsstore.dto.request;

import com.fruitsstore.validator.ValidBangladeshPhone;
import com.fruitsstore.validator.ValidGmail;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Phone is required")
    @ValidBangladeshPhone
    private String phone;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Email is required")
    @ValidGmail
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6)
    private String password;

    public RegisterRequest() {}

    public RegisterRequest(String name, String phone, String address, String email, String password) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.email = email;
        this.password = password;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}