package com.ns.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service for sending WhatsApp notifications
 * Placeholder for WhatsApp Business API integration
 */
@Slf4j
@Service
public class WhatsAppService {
    
    @Value("${notification.channels.whatsapp.api-key:}")
    private String apiKey;
    
    @Value("${notification.channels.whatsapp.enabled:false}")
    private boolean enabled;
    
    /**
     * Send message via WhatsApp
     * TODO: Implement WhatsApp Business API integration
     */
    public void sendMessage(String phoneNumber, String message) {
        if (!enabled) {
            log.warn("WhatsApp channel is disabled");
            throw new RuntimeException("WhatsApp channel is not enabled");
        }
        
        try {
            log.info("Sending WhatsApp message to: {}", phoneNumber);
            
            // TODO: Implement WhatsApp Business API call
            
            log.warn("WhatsApp integration not yet implemented");
            throw new RuntimeException("WhatsApp integration not yet implemented");
            
        } catch (Exception e) {
            log.error("Failed to send WhatsApp message: {}", e.getMessage());
            throw new RuntimeException("Failed to send WhatsApp message: " + e.getMessage(), e);
        }
    }
}
