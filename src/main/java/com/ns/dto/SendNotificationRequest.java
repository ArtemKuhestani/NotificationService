package com.ns.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for sending notifications
 * Includes validation to prevent abuse
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendNotificationRequest {
    
    @NotBlank(message = "Channel type is required")
    @Pattern(regexp = "EMAIL|SMS|TELEGRAM|WHATSAPP", message = "Invalid channel type")
    private String channelType;
    
    @NotBlank(message = "Recipient is required")
    @Size(max = 255, message = "Recipient must not exceed 255 characters")
    private String recipient;
    
    @Size(max = 255, message = "Subject must not exceed 255 characters")
    private String subject; // Optional, mainly for EMAIL
    
    @NotBlank(message = "Message body is required")
    @Size(max = 10000, message = "Message body must not exceed 10000 characters") // Prevent huge messages
    private String messageBody;
    
    // Optional: API Key for authentication (can also be in header)
    private String apiKey;
    
    /**
     * Validate email format for EMAIL channel
     */
    public boolean isValidEmail() {
        if (!"EMAIL".equals(channelType)) {
            return true;
        }
        return recipient != null && recipient.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
    
    /**
     * Validate phone number format for SMS, TELEGRAM, WHATSAPP channels
     */
    public boolean isValidPhone() {
        if ("EMAIL".equals(channelType)) {
            return true;
        }
        return recipient != null && recipient.matches("^\\+?[1-9]\\d{1,14}$");
    }
}
