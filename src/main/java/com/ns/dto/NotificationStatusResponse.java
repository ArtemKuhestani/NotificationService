package com.ns.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for notification status
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationStatusResponse {
    
    private Long notificationId;
    private String channelType;
    private String recipient;
    private String status;
    private Integer retryCount;
    private String errorMessage;
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;
    private LocalDateTime updatedAt;
    
    /**
     * Check if notification was successfully sent
     */
    public boolean isSuccessful() {
        return "SENT".equals(status);
    }
    
    /**
     * Check if notification is still pending
     */
    public boolean isPending() {
        return "PENDING".equals(status) || "SENDING".equals(status);
    }
}
