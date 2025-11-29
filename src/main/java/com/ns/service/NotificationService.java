package com.ns.service;

import com.ns.dto.NotificationStatusResponse;
import com.ns.dto.SendNotificationRequest;
import com.ns.entity.ApiClient;
import com.ns.entity.Notification;
import com.ns.repository.ApiClientRepository;
import com.ns.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Main notification service
 * Handles notification routing, sending, and retry logic
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final ApiClientRepository apiClientRepository;
    private final EmailService emailService;
    private final TelegramService telegramService;
    private final WhatsAppService whatsAppService;
    private final SmsService smsService;
    
    @Value("${notification.retry.max-attempts:3}")
    private int maxRetryAttempts;
    
    @Value("${notification.retry.delay-milliseconds:5000}")
    private long retryDelayMs;
    
    /**
     * Send notification
     */
    @Async
    public Long sendNotification(SendNotificationRequest request, String apiKey) {
        log.info("Processing notification request: channel={}, recipient={}", 
                request.getChannelType(), request.getRecipient());
        
        // Validate API client
        ApiClient client = null;
        if (apiKey != null && !apiKey.isEmpty()) {
            client = apiClientRepository.findByApiKey(apiKey)
                    .orElseThrow(() -> new RuntimeException("Invalid API key"));
        }
        
        // Validate recipient format
        if (!validateRecipient(request)) {
            throw new RuntimeException("Invalid recipient format for channel type");
        }
        
        // Create notification record
        Notification notification = Notification.builder()
                .clientId(client != null ? client.getClientId() : null)
                .channelType(request.getChannelType())
                .recipient(request.getRecipient())
                .subject(request.getSubject())
                .messageBody(request.getMessageBody())
                .status("PENDING")
                .retryCount(0)
                .build();
        
        notification = notificationRepository.save(notification);
        
        // Send notification asynchronously
        sendNotificationAsync(notification);
        
        return notification.getNotificationId();
    }
    
    /**
     * Validate recipient format based on channel type
     */
    private boolean validateRecipient(SendNotificationRequest request) {
        return switch (request.getChannelType()) {
            case "EMAIL" -> request.isValidEmail();
            case "SMS", "TELEGRAM", "WHATSAPP" -> request.isValidPhone();
            default -> false;
        };
    }
    
    /**
     * Send notification asynchronously with retry logic
     */
    @Async
    public void sendNotificationAsync(Notification notification) {
        try {
            log.info("Sending notification ID: {}", notification.getNotificationId());
            
            // Update status to SENDING
            notificationRepository.updateStatus(
                    notification.getNotificationId(), 
                    "SENDING", 
                    null
            );
            
            // Route to appropriate channel
            sendToChannel(notification);
            
            // Update status to SENT
            notificationRepository.updateStatus(
                    notification.getNotificationId(), 
                    "SENT", 
                    null
            );
            
            log.info("Notification sent successfully: {}", notification.getNotificationId());
            
        } catch (Exception e) {
            log.error("Failed to send notification {}: {}", 
                    notification.getNotificationId(), e.getMessage());
            
            handleFailure(notification, e.getMessage());
        }
    }
    
    /**
     * Route notification to appropriate channel
     */
    private void sendToChannel(Notification notification) {
        switch (notification.getChannelType()) {
            case "EMAIL" -> emailService.sendSimpleEmail(
                    notification.getRecipient(),
                    notification.getSubject() != null ? notification.getSubject() : "Notification",
                    notification.getMessageBody()
            );
            case "SMS" -> smsService.sendSms(
                    notification.getRecipient(),
                    notification.getMessageBody()
            );
            case "TELEGRAM" -> telegramService.sendMessage(
                    notification.getRecipient(),
                    notification.getMessageBody()
            );
            case "WHATSAPP" -> whatsAppService.sendMessage(
                    notification.getRecipient(),
                    notification.getMessageBody()
            );
            default -> throw new RuntimeException("Unsupported channel type: " + notification.getChannelType());
        }
    }
    
    /**
     * Handle notification failure with retry logic
     */
    private void handleFailure(Notification notification, String errorMessage) {
        notification.incrementRetryCount();
        
        if (notification.canRetry(maxRetryAttempts)) {
            log.info("Scheduling retry for notification {} (attempt {}/{})", 
                    notification.getNotificationId(), 
                    notification.getRetryCount(), 
                    maxRetryAttempts);
            
            notificationRepository.updateStatus(
                    notification.getNotificationId(),
                    "PENDING",
                    errorMessage
            );
            notificationRepository.updateRetryCount(
                    notification.getNotificationId(),
                    notification.getRetryCount()
            );
            
            // Schedule retry
            scheduleRetry(notification);
        } else {
            log.error("Max retry attempts reached for notification: {}", 
                    notification.getNotificationId());
            
            notificationRepository.updateStatus(
                    notification.getNotificationId(),
                    "FAILED",
                    errorMessage
            );
            notificationRepository.updateRetryCount(
                    notification.getNotificationId(),
                    notification.getRetryCount()
            );
        }
    }
    
    /**
     * Schedule notification retry
     */
    @Async
    protected void scheduleRetry(Notification notification) {
        try {
            Thread.sleep(retryDelayMs);
            sendNotificationAsync(notification);
        } catch (InterruptedException e) {
            log.error("Retry interrupted for notification: {}", notification.getNotificationId());
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Get notification status by ID
     */
    public NotificationStatusResponse getNotificationStatus(Long id) {
        log.debug("Getting status for notification: {}", id);
        
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));
        
        return NotificationStatusResponse.builder()
                .notificationId(notification.getNotificationId())
                .channelType(notification.getChannelType())
                .recipient(notification.getRecipient())
                .status(notification.getStatus())
                .retryCount(notification.getRetryCount())
                .errorMessage(notification.getErrorMessage())
                .createdAt(notification.getCreatedAt())
                .sentAt(notification.getSentAt())
                .build();
    }
    
    /**
     * Get all notifications
     */
    public List<NotificationStatusResponse> getAllNotifications() {
        log.debug("Getting all notifications");
        
        return notificationRepository.findAll().stream()
                .map(n -> NotificationStatusResponse.builder()
                        .notificationId(n.getNotificationId())
                        .channelType(n.getChannelType())
                        .recipient(n.getRecipient())
                        .status(n.getStatus())
                        .retryCount(n.getRetryCount())
                        .errorMessage(n.getErrorMessage())
                        .createdAt(n.getCreatedAt())
                        .sentAt(n.getSentAt())
                        .build())
                .collect(Collectors.toList());
    }
    
    /**
     * Get notifications by status
     */
    public List<NotificationStatusResponse> getNotificationsByStatus(String status) {
        log.debug("Getting notifications with status: {}", status);
        
        return notificationRepository.findByStatus(status).stream()
                .map(n -> NotificationStatusResponse.builder()
                        .notificationId(n.getNotificationId())
                        .channelType(n.getChannelType())
                        .recipient(n.getRecipient())
                        .status(n.getStatus())
                        .retryCount(n.getRetryCount())
                        .errorMessage(n.getErrorMessage())
                        .createdAt(n.getCreatedAt())
                        .sentAt(n.getSentAt())
                        .updatedAt(n.getUpdatedAt())
                        .build())
                .toList();
    }
    
    /**
     * Manual Retry (TZ 3.1 requirement - "Возможность ручного перезапуска неудачных отправок")
     */
    public boolean manualRetry(Long notificationId) {
        log.info("Manual retry requested for notification: {}", notificationId);
        
        var notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationId));
        
        // Check if can retry
        if ("SENT".equals(notification.getStatus())) {
            log.warn("Cannot retry notification {} - already sent", notificationId);
            return false;
        }
        
        if (notification.isExpired()) {
            log.warn("Cannot retry notification {} - expired", notificationId);
            return false;
        }
        
        // Reset status and retry
        notification.setStatus("PENDING");
        notification.incrementRetryCount();
        notificationRepository.updateStatus(notificationId, "PENDING", null);
        notificationRepository.updateRetryCount(notificationId, notification.getRetryCount());
        
        // Trigger immediate send
        sendToChannel(notification);
        
        log.info("Manual retry completed for notification: {}", notificationId);
        return true;
    }
    
    /**
     * Cleanup expired notifications (TTL enforcement - TZ 2.4)
     * Runs daily at midnight
     */
    @Scheduled(cron = "0 0 0 * * *")
    public void cleanupExpiredNotifications() {
        log.info("Running expired notifications cleanup job");
        
        int deleted = notificationRepository.deleteExpiredNotifications();
        
        if (deleted > 0) {
            log.info("Cleanup completed: {} expired notifications deleted", deleted);
        } else {
            log.debug("Cleanup completed: no expired notifications found");
        }
    }
}
