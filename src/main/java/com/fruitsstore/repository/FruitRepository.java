package com.fruitsstore.repository;

import com.fruitsstore.model.Fruit;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class FruitRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final SimpleJdbcInsert fruitInsert;

    public FruitRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate, DataSource dataSource) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
        this.fruitInsert = new SimpleJdbcInsert(dataSource)
                .withTableName("fruit")
                .usingGeneratedKeyColumns("id");
    }

    /**
     * RowMapper now reads ALL columns including description, image_url, is_available.
     * Uses getObject for nullable columns to avoid NullPointerException.
     */
    private final RowMapper<Fruit> rowMapper = (rs, rowNum) -> {
        Fruit fruit = new Fruit();
        fruit.setId(rs.getLong("id"));
        fruit.setName(rs.getString("name"));
        fruit.setAvailableQuantity(rs.getInt("available_quantity"));
        fruit.setUnitPrice(rs.getBigDecimal("unit_price"));
        fruit.setDescription(rs.getString("description"));
        fruit.setImageUrl(rs.getString("image_url"));
        // is_available stored as TINYINT — map to Boolean
        fruit.setIsAvailable(rs.getBoolean("is_available"));
        fruit.setCreatedAt(rs.getTimestamp("created_at"));
        fruit.setUpdatedAt(rs.getTimestamp("updated_at"));
        return fruit;
    };

    public List<Fruit> findAllAvailable() {
        String sql = "SELECT * FROM fruit WHERE available_quantity > 0 AND is_available = 1 ORDER BY name";
        return namedParameterJdbcTemplate.query(sql, new MapSqlParameterSource(), rowMapper);
    }

    public Optional<Fruit> findById(Long id) {
        String sql = "SELECT * FROM fruit WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("id", id);
        List<Fruit> fruits = namedParameterJdbcTemplate.query(sql, params, rowMapper);
        return fruits.isEmpty() ? Optional.empty() : Optional.of(fruits.get(0));
    }

    public Optional<Fruit> findByName(String name) {
        String sql = "SELECT * FROM fruit WHERE LOWER(name) = LOWER(:name)";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("name", name);
        List<Fruit> fruits = namedParameterJdbcTemplate.query(sql, params, rowMapper);
        return fruits.isEmpty() ? Optional.empty() : Optional.of(fruits.get(0));
    }

    /**
     * Save a new fruit — includes optional columns description, image_url, is_available.
     */
    public Fruit save(Fruit fruit) {
        Map<String, Object> params = new HashMap<>();
        params.put("name",               fruit.getName());
        params.put("available_quantity", fruit.getAvailableQuantity() != null ? fruit.getAvailableQuantity() : 0);
        params.put("unit_price",         fruit.getUnitPrice());
        params.put("description",        fruit.getDescription());
        params.put("image_url",          fruit.getImageUrl());
        params.put("is_available",       Boolean.TRUE.equals(fruit.getIsAvailable()) ? 1 : 1); // default available
        Number newId = fruitInsert.executeAndReturnKey(params);
        fruit.setId(newId.longValue());
        return fruit;
    }

    public void update(Fruit fruit) {
        String sql = "UPDATE fruit SET name = :name, available_quantity = :availableQuantity, " +
                "unit_price = :unitPrice, updated_at = CURRENT_TIMESTAMP WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id",                fruit.getId())
                .addValue("name",              fruit.getName())
                .addValue("availableQuantity", fruit.getAvailableQuantity())
                .addValue("unitPrice",         fruit.getUnitPrice());
        namedParameterJdbcTemplate.update(sql, params);
    }

    public void decreaseQuantity(Long fruitId, Integer quantity) {
        String sql = "UPDATE fruit SET available_quantity = available_quantity - :quantity WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id",       fruitId)
                .addValue("quantity", quantity);
        namedParameterJdbcTemplate.update(sql, params);
    }

    public void increaseQuantity(Long fruitId, Integer quantity) {
        String sql = "UPDATE fruit SET available_quantity = available_quantity + :quantity WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id",       fruitId)
                .addValue("quantity", quantity);
        namedParameterJdbcTemplate.update(sql, params);
    }

    /**
     * Increase or safely decrease stock.
     * Returns false if decrease would make quantity negative (insufficient stock).
     */
    public boolean updateQuantity(Long id, Integer qty, boolean increase) {
        String sql = increase
                ? "UPDATE fruit SET available_quantity = available_quantity + :qty, updated_at = CURRENT_TIMESTAMP WHERE id = :id"
                : "UPDATE fruit SET available_quantity = available_quantity - :qty, updated_at = CURRENT_TIMESTAMP WHERE id = :id AND available_quantity >= :qty";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id",  id)
                .addValue("qty", qty);
        return namedParameterJdbcTemplate.update(sql, params) > 0;
    }

    public boolean updatePrice(Long id, BigDecimal price) {
        String sql = "UPDATE fruit SET unit_price = :price, updated_at = CURRENT_TIMESTAMP WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id",    id)
                .addValue("price", price);
        return namedParameterJdbcTemplate.update(sql, params) > 0;
    }

    public boolean updateAvailability(Long id, boolean available) {
        String sql = "UPDATE fruit SET is_available = :avail, updated_at = CURRENT_TIMESTAMP WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id",    id)
                .addValue("avail", available ? 1 : 0);
        return namedParameterJdbcTemplate.update(sql, params) > 0;
    }

    public List<Fruit> findAll() {
        String sql = "SELECT * FROM fruit ORDER BY id DESC";
        return namedParameterJdbcTemplate.query(sql, new MapSqlParameterSource(), rowMapper);
    }

    public List<Fruit> searchByName(String keyword) {
        String sql = "SELECT * FROM fruit WHERE LOWER(name) LIKE LOWER(:keyword) ORDER BY name";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("keyword", "%" + keyword + "%");
        return namedParameterJdbcTemplate.query(sql, params, rowMapper);
    }
}
