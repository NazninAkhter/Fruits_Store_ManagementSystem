package com.fruitsstore.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final NamedParameterJdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;

    public DatabaseInitializer(NamedParameterJdbcTemplate jdbc,
                                PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("DatabaseInitializer: encoding seed passwords …");
        encodeIfPlaceholder("admin@fruitsstore.com", "admin123");
        encodeIfPlaceholder("rahim@gmail.com",       "rahim123");
        encodeIfPlaceholder("ahona@gmail.com",        "ahona123");
        log.info("DatabaseInitializer: seed passwords ready.");
    }


    private void encodeIfPlaceholder(String email, String rawPassword) {
        String current = jdbc.queryForObject(
                "SELECT password FROM customer WHERE email = :email",
                new MapSqlParameterSource("email", email),
                String.class);

        if (current == null) {
            log.warn("  No customer found for email={}", email);
            return;
        }


        if (!current.startsWith("$2")) {
            String encoded = passwordEncoder.encode(rawPassword);
            jdbc.update(
                    "UPDATE customer SET password = :pwd WHERE email = :email",
                    new MapSqlParameterSource()
                            .addValue("pwd",   encoded)
                            .addValue("email", email));
            log.info("  Password encoded for {}", email);
        } else {
            log.info("  Password already encoded for {}", email);
        }
    }
}
