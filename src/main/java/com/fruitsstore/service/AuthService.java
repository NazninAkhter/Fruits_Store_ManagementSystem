package com.fruitsstore.service;

import com.fruitsstore.config.SecurityConfig;
import com.fruitsstore.dto.request.LoginRequest;
import com.fruitsstore.dto.request.RegisterRequest;
import com.fruitsstore.dto.response.ApiResponse;
import com.fruitsstore.dto.response.AuthResponse;
import com.fruitsstore.exception.DuplicateResourceException;
import com.fruitsstore.model.Customer;
import com.fruitsstore.repository.CustomerRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Transactional
    public ApiResponse<AuthResponse> register(RegisterRequest req) {

        if (customerRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new DuplicateResourceException(
                    "Email '" + req.getEmail() + "' is already registered. Please use a different email.");
        }

        if (customerRepository.findByPhone(req.getPhone()).isPresent()) {
            throw new DuplicateResourceException(
                    "Phone number '" + req.getPhone() + "' is already registered. Please use a different phone number.");
        }

        Customer customer = new Customer();
        customer.setName(req.getName());
        customer.setPhone(req.getPhone());
        customer.setAddress(req.getAddress());
        customer.setEmail(req.getEmail());
        customer.setPassword(passwordEncoder.encode(req.getPassword()));
        customer.setRole("CUSTOMER");

        Customer saved = customerRepository.save(customer);
        return ApiResponse.success(AuthResponse.fromCustomer(saved), "Registration successful");
    }


    @Transactional
    public ApiResponse<AuthResponse> authenticate(LoginRequest req, HttpServletRequest httpRequest) {
        Customer customer = customerRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(req.getPassword(), customer.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }


        HttpSession oldSession = httpRequest.getSession(false);
        if (oldSession != null) oldSession.invalidate();

        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(SecurityConfig.SESSION_CUSTOMER_ID,    customer.getId());
        session.setAttribute(SecurityConfig.SESSION_CUSTOMER_EMAIL, customer.getEmail());
        session.setAttribute(SecurityConfig.SESSION_CUSTOMER_ROLE,  customer.getRole());

        return ApiResponse.success(AuthResponse.fromCustomer(customer), "Login successful");
    }


    public ApiResponse<Void> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) session.invalidate();
        return ApiResponse.success(null, "Logged out successfully");
    }
}
