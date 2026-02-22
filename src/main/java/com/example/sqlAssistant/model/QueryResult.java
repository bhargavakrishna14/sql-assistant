package com.example.sqlAssistant.model;

import java.util.List;

public record QueryResult(
        String sql,
        List<String> headers,
        List<List<String>> rows,
        long executionTimeMs
) {
    public QueryResult {
        headers = headers == null ? List.of() : headers;
        rows = rows == null ? List.of() : rows;
    }

    public boolean hasResults() {
        return !headers.isEmpty() && !rows.isEmpty();
    }
}