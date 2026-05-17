package com.fruitsstore.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;


@Configuration
public class DatabaseConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);

    @Value("${db.host:localhost}")
    private String host;

    @Value("${db.port:3305}")
    private String port;

    @Value("${db.name:fruits_store}")
    private String dbName;

    @Value("${spring.datasource.username:root}")
    private String username;

    @Value("${spring.datasource.password:root123}")
    private String password;

    @Bean
    @Primary
    public DataSource dataSource() {

        String rootUrl = "jdbc:mysql://" + host + ":" + port +
                "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        try (Connection conn = DriverManager.getConnection(rootUrl, username, password);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + dbName + "`");
            log.info("Database '{}' is ready.", dbName);
        } catch (Exception e) {
            log.warn("Could not pre-create database (may already exist): {}", e.getMessage());
        }

        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName("com.mysql.cj.jdbc.Driver");
        ds.setUrl("jdbc:mysql://" + host + ":" + port + "/" + dbName +
                "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
        ds.setUsername(username);
        ds.setPassword(password);
        return ds;
    }
}
