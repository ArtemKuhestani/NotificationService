package com.ns.controller;

import com.ns.dto.NotificationStatusResponse;
import com.ns.dto.SendNotificationRequest;
import com.ns.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Notification controller
 * Handles notification sending and status checking endpoints
 */
@Tag(name = "Notifications", description = "Notification management endpoints")
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;
    
    /**
     * Send notification endpoint
     * POST /api/v1/send
     */
    @Operation(summary = "Send notification", 
               description = "Send notification through specified channel (EMAIL, SMS, TELEGRAM, WHATSAPP)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notification queued successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping("/send")
    public ResponseEntity<?> sendNotification(
            @Valid @RequestBody SendNotificationRequest request,
            @RequestHeader(value = "X-API-Key", required = false) String apiKey) {
        
        log.info("Notification send request: channel={}, recipient={}", 
                request.getChannelType(), request.getRecipient());
        
        try {
            // Use API key from header if not in request body
            String effectiveApiKey = apiKey != null ? apiKey : request.getApiKey();
            
            Long notificationId = notificationService.sendNotification(request, effectiveApiKey);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("notificationId", notificationId);
            response.put("message", "Notification queued for delivery");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Failed to send notification: {}", e.getMessage());
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * Get notification status endpoint
     * GET /api/v1/status/{id}
     */
    @Operation(summary = "Get notification status", 
               description = "Check the delivery status of a notification by ID")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Notification not found")
    })
    @GetMapping("/status/{id}")
    public ResponseEntity<?> getNotificationStatus(@PathVariable Long id) {
        log.info("Status check request for notification: {}", id);
        
        try {
            NotificationStatusResponse response = notificationService.getNotificationStatus(id);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Failed to get notification status: {}", e.getMessage());
            
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Get all notifications endpoint
     * GET /api/v1/notifications
     */
    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationStatusResponse>> getAllNotifications() {
        log.info("Get all notifications request");
        
        try {
            List<NotificationStatusResponse> notifications = notificationService.getAllNotifications();
            return ResponseEntity.ok(notifications);
            
        } catch (Exception e) {
            log.error("Failed to get notifications: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get notifications by status endpoint
     * GET /api/v1/notifications/status/{status}
     */
    @GetMapping("/notifications/status/{status}")
    public ResponseEntity<List<NotificationStatusResponse>> getNotificationsByStatus(@PathVariable String status) {
        log.info("Get notifications by status request: {}", status);
        
        try {
            List<NotificationStatusResponse> notifications = notificationService.getNotificationsByStatus(status);
            return ResponseEntity.ok(notifications);
            
        } catch (Exception e) {
            log.error("Failed to get notifications by status: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Manual retry for failed notification (TZ 3.1 requirement)
     * POST /api/v1/retry/{id}
     */
    @Operation(summary = "Manual retry", 
               description = "Manually retry a failed notification")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Retry initiated"),
        @ApiResponse(responseCode = "404", description = "Notification not found"),
        @ApiResponse(responseCode = "400", description = "Cannot retry this notification")
    })
    @PostMapping("/retry/{id}")
    public ResponseEntity<?> retryNotification(@PathVariable Long id) {
        log.info("Manual retry request for notification: {}", id);
        
        try {
            boolean retried = notificationService.manualRetry(id);
            
            if (retried) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Notification retry initiated");
                response.put("notificationId", id);
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Cannot retry this notification (already sent or expired)");
                return ResponseEntity.badRequest().body(error);
            }
        } catch (Exception e) {
            log.error("Error retrying notification {}: {}", id, e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to retry notification: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }
}
