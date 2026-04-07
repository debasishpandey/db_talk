package org.dbtalk.dbtalkbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QueryService {

    private final JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> executeSelect(String sql) {

        // 🔒 safety check
        if (!sql.trim().toLowerCase().startsWith("select")) {
            throw new RuntimeException("Only SELECT queries are allowed");
        }

        return jdbcTemplate.queryForList(sql);
    }
}