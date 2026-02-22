package com.example.sqlAssistant.service.impl;

import com.example.sqlAssistant.exception.SqlExecutionException;
import com.example.sqlAssistant.service.SqlExecutorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class SqlExecutorServiceImpl implements SqlExecutorService {

    private static final Logger logger = LoggerFactory.getLogger(SqlExecutorServiceImpl.class);
    private final JdbcTemplate jdbcTemplate;

    public SqlExecutorServiceImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<List<String>> execute(String sql) {
        logger.info("Executing SQL query: {}", sql);
        List<List<String>> result = new ArrayList<>();

        if (!isSafeQuery(sql)) {
            logger.warn("Unsafe SQL detected: {}", sql);
            throw new SqlExecutionException("Unsafe SQL request detected", sql);
        }

        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            logger.debug("Query returned {} rows", rows.size());

            if (rows.isEmpty()) {
                return result;
            }

            List<String> headers = new ArrayList<>(rows.get(0).keySet());
            result.add(headers);

            for (Map<String, Object> row : rows) {
                List<String> rowData = new ArrayList<>();
                for (String col : headers) {
                    Object value = row.get(col);
                    rowData.add(value != null ? String.valueOf(value) : "null");
                }
                result.add(rowData);
            }

            return result;
        } catch (Exception e) {
            logger.error("Error executing SQL query: {}", e.getMessage(), e);
            throw new SqlExecutionException("Error executing SQL query: " + e.getMessage(), sql, e);
        }
    }

    private boolean isSafeQuery(String sql) {

        if (sql == null || sql.isBlank()) {
            return false;
        }

        String normalizedSql = sql.trim().toUpperCase();

        if (!normalizedSql.startsWith("SELECT")) {
            return false;
        }

        // Allow only one optional trailing semicolon
        if (normalizedSql.contains(";")) {
            if (!normalizedSql.endsWith(";") ||
                    normalizedSql.substring(0, normalizedSql.length() - 1).contains(";")) {
                return false;
            }
        }

        if (normalizedSql.contains("--") ||
                normalizedSql.contains("/*") ||
                normalizedSql.contains("*/")) {
            return false;
        }

        if (normalizedSql.contains("UNION")) {
            return false;
        }

        if (!normalizedSql.matches(".*\\bFROM\\s+AI_SERVICES\\b.*")) {
            return false;
        }

        String forbiddenPattern =
                "\\b(INSERT|UPDATE|DELETE|DROP|ALTER|TRUNCATE|CREATE|EXEC|EXECUTE|MERGE|GRANT|REVOKE)\\b";

        if (normalizedSql.matches(".*" + forbiddenPattern + ".*")) {
            return false;
        }

        return true;
    }
}
