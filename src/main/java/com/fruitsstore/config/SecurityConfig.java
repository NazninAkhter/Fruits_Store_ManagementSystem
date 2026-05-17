package com.fruitsstore.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fruitsstore.dto.response.ApiResponse;
import com.fruitsstore.model.Customer;
import com.fruitsstore.repository.CustomerRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.Collections;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    public static final String SESSION_CUSTOMER_ID   = "CUSTOMER_ID";
    public static final String SESSION_CUSTOMER_EMAIL = "CUSTOMER_EMAIL";
    public static final String SESSION_CUSTOMER_ROLE  = "CUSTOMER_ROLE";

    private final CustomerRepository customerRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public SecurityConfig(CustomerRepository customerRepository, ObjectMapper objectMapper) {
        this.customerRepository = customerRepository;
        this.objectMapper = objectMapper;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .maximumSessions(1)
            )
            .authorizeHttpRequests(auth -> auth

                .requestMatchers(HttpMethod.POST, "/auth/register", "/auth/login").permitAll()

                .requestMatchers(HttpMethod.GET, "/fruits", "/fruits/**").permitAll()

                .requestMatchers("/admin/**").hasRole("ADMIN")

                .requestMatchers("/orders/**", "/returns/**").hasAnyRole("CUSTOMER", "ADMIN")

                .anyRequest().authenticated()
            )

            .addFilterBefore(new SessionAuthFilter(customerRepository),
                             UsernamePasswordAuthenticationFilter.class)

            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, authEx) -> {
                    res.setStatus(HttpStatus.UNAUTHORIZED.value());
                    res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    ApiResponse<Void> body = ApiResponse.error("Please login first", HttpStatus.UNAUTHORIZED);
                    objectMapper.writeValue(res.getWriter(), body);
                })
                .accessDeniedHandler((req, res, accessEx) -> {
                    res.setStatus(HttpStatus.FORBIDDEN.value());
                    res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    ApiResponse<Void> body = ApiResponse.error("Access denied: insufficient role", HttpStatus.FORBIDDEN);
                    objectMapper.writeValue(res.getWriter(), body);
                })
            );

        return http.build();
    }


    static class SessionAuthFilter extends OncePerRequestFilter {

        private final CustomerRepository repo;

        SessionAuthFilter(CustomerRepository repo) {
            this.repo = repo;
        }

        @Override
        protected void doFilterInternal(HttpServletRequest req,
                                        HttpServletResponse res,
                                        FilterChain chain) throws ServletException, IOException {
            HttpSession session = req.getSession(false);
            if (session != null) {
                Long customerId   = (Long)   session.getAttribute(SESSION_CUSTOMER_ID);
                String email      = (String) session.getAttribute(SESSION_CUSTOMER_EMAIL);
                String role       = (String) session.getAttribute(SESSION_CUSTOMER_ROLE);

                if (customerId != null && email != null && role != null) {

                    req.setAttribute("customerId",    customerId);
                    req.setAttribute("customerEmail", email);
                    req.setAttribute("customerRole",  role);


                    String grantedRole = "ROLE_" + role;
                    var authToken = new org.springframework.security.authentication
                            .UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                Collections.singletonList(new SimpleGrantedAuthority(grantedRole))
                            );
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

            chain.doFilter(req, res);
        }
    }
}
