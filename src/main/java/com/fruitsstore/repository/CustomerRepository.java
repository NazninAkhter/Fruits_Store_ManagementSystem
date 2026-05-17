package com.fruitsstore.repository;

import com.fruitsstore.model.Customer;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class CustomerRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    public CustomerRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate, DataSource dataSource) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
        this.simpleJdbcInsert = new SimpleJdbcInsert(dataSource)
                .withTableName("customer")
                .usingGeneratedKeyColumns("id");
    }

    private final RowMapper<Customer> rowMapper = (rs, rowNum) -> {
        Customer customer = new Customer();
        customer.setId(rs.getLong("id"));
        customer.setName(rs.getString("name"));
        customer.setPhone(rs.getString("phone"));
        customer.setAddress(rs.getString("address"));
        customer.setEmail(rs.getString("email"));
        customer.setPassword(rs.getString("password"));
        customer.setRole(rs.getString("role"));
        customer.setCreatedAt(rs.getTimestamp("created_at"));
        customer.setUpdatedAt(rs.getTimestamp("updated_at"));
        return customer;
    };

    public Optional<Customer> findByEmail(String email) {
        String sql = "SELECT * FROM customer WHERE email = :email";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("email", email);
        List<Customer> customers = namedParameterJdbcTemplate.query(sql, params, rowMapper);
        return customers.isEmpty() ? Optional.empty() : Optional.of(customers.get(0));
    }

    public Optional<Customer> findByPhone(String phone) {
        String sql = "SELECT * FROM customer WHERE phone = :phone";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("phone", phone);
        List<Customer> customers = namedParameterJdbcTemplate.query(sql, params, rowMapper);
        return customers.isEmpty() ? Optional.empty() : Optional.of(customers.get(0));
    }

    public boolean existsByEmailOrPhone(String email, String phone) {
        String sql = "SELECT COUNT(*) FROM customer WHERE email = :email OR phone = :phone";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("email", email)
                .addValue("phone", phone);
        Integer count = namedParameterJdbcTemplate.queryForObject(sql, params, Integer.class);
        return count != null && count > 0;
    }

    public Customer save(Customer customer) {
        Map<String, Object> params = new HashMap<>();
        params.put("name", customer.getName());
        params.put("phone", customer.getPhone());
        params.put("address", customer.getAddress());
        params.put("email", customer.getEmail());
        params.put("password", customer.getPassword());
        params.put("role", customer.getRole() != null ? customer.getRole() : "CUSTOMER");
        Number newId = simpleJdbcInsert.executeAndReturnKey(params);
        customer.setId(newId.longValue());
        return customer;
    }

    public Optional<Customer> findById(Long id) {
        String sql = "SELECT * FROM customer WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("id", id);
        List<Customer> customers = namedParameterJdbcTemplate.query(sql, params, rowMapper);
        return customers.isEmpty() ? Optional.empty() : Optional.of(customers.get(0));
    }

    public List<Customer> findAll() {
        String sql = "SELECT * FROM customer ORDER BY id DESC";
        return namedParameterJdbcTemplate.query(sql, new MapSqlParameterSource(), rowMapper);
    }

    public void updatePassword(Long id, String encodedPassword) {
        String sql = "UPDATE customer SET password = :password WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("password", encodedPassword);
        namedParameterJdbcTemplate.update(sql, params);
    }
}
