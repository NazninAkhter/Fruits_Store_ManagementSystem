package com.fruitsstore.repository;

import com.fruitsstore.model.Return;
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
public class ReturnRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final SimpleJdbcInsert returnInsert;

    public ReturnRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate, DataSource dataSource) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
        // FIX: Use SimpleJdbcInsert instead of RETURNING id (MySQL-incompatible)
        this.returnInsert = new SimpleJdbcInsert(dataSource)
                .withTableName("`returns`")   // FIX: matches the corrected schema table name
                .usingGeneratedKeyColumns("id");
    }

    private final RowMapper<Return> rowMapper = (rs, i) -> Return.builder()
            .id(rs.getLong("id"))
            .orderItemId(rs.getLong("order_item_id"))
            .customerId(rs.getLong("customer_id"))
            .reason(rs.getString("reason"))
            .description(rs.getString("description"))
            .status(Return.ReturnStatus.valueOf(rs.getString("status")))
            .requestedAt(rs.getTimestamp("requested_at") != null
                    ? rs.getTimestamp("requested_at").toLocalDateTime() : null)
            .resolvedAt(rs.getTimestamp("resolved_at") != null
                    ? rs.getTimestamp("resolved_at").toLocalDateTime() : null)
            .refundAmount(rs.getBigDecimal("refund_amount"))
            .build();

    // FIX: replaced MySQL-incompatible "INSERT ... RETURNING id" with SimpleJdbcInsert
    public Return save(Return r) {
        Map<String, Object> params = new HashMap<>();
        params.put("order_item_id", r.getOrderItemId());
        params.put("customer_id", r.getCustomerId());
        params.put("reason", r.getReason());
        params.put("description", r.getDescription());
        params.put("status", r.getStatus().name());
        Number newId = returnInsert.executeAndReturnKey(params);
        r.setId(newId.longValue());
        return r;
    }

    public Optional<Return> findById(Long id) {
        String sql = "SELECT * FROM `returns` WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("id", id);
        List<Return> results = namedParameterJdbcTemplate.query(sql, params, rowMapper);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public List<Return> findByCustomerId(Long cid) {
        String sql = "SELECT * FROM `returns` WHERE customer_id = :customerId ORDER BY requested_at DESC";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("customerId", cid);
        return namedParameterJdbcTemplate.query(sql, params, rowMapper);
    }

    public boolean updateReturnStatus(Long id, Return.ReturnStatus status) {
        String sql = "UPDATE `returns` SET status = :status, resolved_at = CURRENT_TIMESTAMP WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("status", status.name());
        return namedParameterJdbcTemplate.update(sql, params) > 0;
    }

    public boolean updateRefundAmount(Long id, BigDecimal amount) {
        String sql = "UPDATE `returns` SET refund_amount = :amount WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("amount", amount);
        return namedParameterJdbcTemplate.update(sql, params) > 0;
    }

    public List<Return> findAll() {
        String sql = "SELECT * FROM `returns` ORDER BY requested_at DESC";
        return namedParameterJdbcTemplate.query(sql, new MapSqlParameterSource(), rowMapper);
    }
}
