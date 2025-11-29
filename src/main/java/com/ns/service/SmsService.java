package com.ns.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service for sending SMS notifications
 * Placeholder for SMS gateway integration
 */
@Slf4j
@Service
public class SmsService {
    
    @Value("${notification.channels.sms.api-key:}")
    private String apiKey;
    
    @Value("${notification.channels.sms.enabled:false}")
    private boolean enabled;
    
    /**
     * Send SMS message
     * TODO: Implement SMS gateway integration (Twilio, Nexmo, etc.)
     */
    public void sendSms(String phoneNumber, String message) {
        if (!enabled) {
            log.warn("SMS channel is disabled");
            throw new RuntimeException("SMS channel is not enabled");
        }
        
        try {
            log.info("Sending SMS to: {}", phoneNumber);
            
            // TODO: Implement SMS gateway API call
            // Example with Twilio:
            // Twilio.init(accountSid, authToken);
            // Message.creator(
            //     new PhoneNumber(phoneNumber),
            //     new PhoneNumber(fromNumber),
            //     message
            // ).create();
            
            log.warn("SMS integration not yet implemented");
            throw new RuntimeException("SMS integration not yet implemented");
            
        } catch (Exception e) {
            log.error("Failed to send SMS: {}", e.getMessage());
            throw new RuntimeException("Failed to send SMS: " + e.getMessage(), e);
        }
    }
}
