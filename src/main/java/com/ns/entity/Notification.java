package com.ns.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity representing a notification record in the system
 * Stores all information about notification requests and their delivery status
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    
    private Long notificationId;
    private Integer clientId;
    private String channelType; // EMAIL, SMS, TELEGRAM, WHATSAPP
    private String recipient;
    private String subject;
    private String messageBody;
    private String status; // PENDING, SENDING, SENT, FAILED
    private Integer retryCount;
    private String errorMessage;
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;
    private LocalDateTime updatedAt;
    private LocalDateTime expiresAt; // TTL field - from TZ 2.4
    
    /**
     * Check if notification can be retried
     */
    public boolean canRetry(int maxAttempts) {
        return retryCount < maxAttempts && "FAILED".equals(status) && !isExpired();
    }
    
    /**
     * Increment retry count
     */
    public void incrementRetryCount() {
        this.retryCount = (this.retryCount == null ? 0 : this.retryCount) + 1;
    }
    
    /**
     * Check if message has expired (TTL)
     * Per TZ 2.4: Messages should be kept until sent or TTL expires
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
}
