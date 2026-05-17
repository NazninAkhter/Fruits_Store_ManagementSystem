package com.fruitsstore.dto.response;

import com.fruitsstore.model.Customer;

public class AuthResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String role;

    public AuthResponse() {}


    public AuthResponse(Long id, String name, String email, String phone,
                        String address, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.role = role;
    }


    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getRole() { return role; }  // ✅ Return String


    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setRole(String role) { this.role = role; }  // ✅ Accept String


    public static AuthResponseBuilder builder() {
        return new AuthResponseBuilder();
    }

    public static class AuthResponseBuilder {
        private Long id;
        private String name, email, phone, address;
        private String role;  // ✅ Changed to String

        public AuthResponseBuilder id(Long id) { this.id = id; return this; }
        public AuthResponseBuilder name(String name) { this.name = name; return this; }
        public AuthResponseBuilder email(String email) { this.email = email; return this; }
        public AuthResponseBuilder phone(String phone) { this.phone = phone; return this; }
        public AuthResponseBuilder address(String address) { this.address = address; return this; }
        public AuthResponseBuilder role(String role) { this.role = role; return this; }  // ✅ Accept String

        public AuthResponse build() {
            return new AuthResponse(id, name, email, phone, address, role);
        }
    }


    public static AuthResponse fromCustomer(Customer c) {
        return builder()
                .id(c.getId())
                .name(c.getName())
                .email(c.getEmail())
                .phone(c.getPhone())
                .address(c.getAddress())
                .role(c.getRole())
                .build();
    }
}