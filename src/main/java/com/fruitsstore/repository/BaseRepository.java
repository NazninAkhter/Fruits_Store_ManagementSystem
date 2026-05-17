package com.fruitsstore.repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public abstract class BaseRepository {
    @Autowired
    protected NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    protected <T> Optional<T> queryForObject(String sql, Map<String, ?> params, RowMapper<T> rowMapper) {
        try { return Optional.ofNullable(namedParameterJdbcTemplate.queryForObject(sql, params, rowMapper)); }
        catch (Exception e) { return Optional.empty(); }
    }
    protected <T> List<T> query(String sql, Map<String, ?> params, RowMapper<T> rowMapper) {
        return namedParameterJdbcTemplate.query(sql, params, rowMapper);
    }
    protected int update(String sql, Map<String, ?> params) {
        return namedParameterJdbcTemplate.update(sql, params);
    }
}