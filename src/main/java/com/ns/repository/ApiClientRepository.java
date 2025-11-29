package com.ns.repository;

import com.ns.entity.ApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for ApiClient entity using JdbcClient
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class ApiClientRepository {
    
    private final JdbcClient jdbcClient;
    
    /**
     * Find API client by API key
     */
    public Optional<ApiClient> findByApiKey(String apiKey) {
        log.debug("Finding API client by key");
        
        return jdbcClient.sql("""
            SELECT client_id, client_name, api_key, is_active, created_at, updated_at
            FROM api_clients
            WHERE api_key = ? AND is_active = true
        """)
        .param(apiKey)
        .query((rs, rowNum) -> ApiClient.builder()
            .clientId(rs.getInt("client_id"))
            .clientName(rs.getString("client_name"))
            .apiKey(rs.getString("api_key"))
            .isActive(rs.getBoolean("is_active"))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
            .build())
        .optional();
    }
    
    /**
     * Find API client by ID
     */
    public Optional<ApiClient> findById(Integer id) {
        log.debug("Finding API client by ID: {}", id);
        
        return jdbcClient.sql("""
            SELECT client_id, client_name, api_key, is_active, created_at, updated_at
            FROM api_clients
            WHERE client_id = ?
        """)
        .param(id)
        .query((rs, rowNum) -> ApiClient.builder()
            .clientId(rs.getInt("client_id"))
            .clientName(rs.getString("client_name"))
            .apiKey(rs.getString("api_key"))
            .isActive(rs.getBoolean("is_active"))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
            .build())
        .optional();
    }
}
