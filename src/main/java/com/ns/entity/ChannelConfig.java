package com.ns.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity representing channel configuration
 * Stores settings for different notification channels
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChannelConfig {
    
    private Integer configId;
    private String channelName;
    private String credentials; // JSON string
    private Boolean isEnabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
