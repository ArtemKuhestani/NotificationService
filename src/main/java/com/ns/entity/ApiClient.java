package com.ns.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity representing an API client
 * External systems that are authorized to use the notification service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiClient {
    
    private Integer clientId;
    private String clientName;
    private String apiKey;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
