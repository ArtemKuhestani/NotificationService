package com.ns.repository;

import com.ns.entity.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Notification entity using JdbcClient
 * Enhanced with TTL support and expired message cleanup
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class NotificationRepository {
    
    private final JdbcClient jdbcClient;
    
    /**
     * Save a new notification to the database with TTL support
     */
    public Notification save(Notification notification) {
        log.debug("Saving notification: {}", notification);
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcClient.sql("""
            INSERT INTO notifications (client_id, channel_type, recipient, subject, message_body, status, retry_count, expires_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """)
        .params(
            notification.getClientId(),
            notification.getChannelType(),
            notification.getRecipient(),
            notification.getSubject(),
            notification.getMessageBody(),
            notification.getStatus(),
            notification.getRetryCount(),
            notification.getExpiresAt() != null ? Timestamp.valueOf(notification.getExpiresAt()) : null
        )
        .update(keyHolder, "notification_id");
        
        Long generatedId = keyHolder.getKeyAs(Long.class);
        notification.setNotificationId(generatedId);
        
        log.info("Notification saved with ID: {}, expires at: {}", generatedId, notification.getExpiresAt());
        return notification;
    }
    
    /**
     * Find notification by ID
     */
    public Optional<Notification> findById(Long id) {
        log.debug("Finding notification by ID: {}", id);
        
        return jdbcClient.sql("""
            SELECT notification_id, client_id, channel_type, recipient, subject, message_body, 
                   status, retry_count, error_message, created_at, sent_at, updated_at, expires_at
            FROM notifications
            WHERE notification_id = ?
        """)
        .param(id)
        .query(this::mapRow)
        .optional();
    }
    
    /**
     * Update notification status
     */
    public void updateStatus(Long id, String status, String errorMessage) {
        log.debug("Updating notification {} status to: {}", id, status);
        
        String sentAtUpdate = "SENT".equals(status) ? ", sent_at = CURRENT_TIMESTAMP" : "";
        
        jdbcClient.sql(String.format("""
            UPDATE notifications
            SET status = ?, error_message = ? %s
            WHERE notification_id = ?
        """, sentAtUpdate))
        .params(status, errorMessage, id)
        .update();
        
        log.info("Notification {} status updated to: {}", id, status);
    }
    
    /**
     * Update retry count
     */
    public void updateRetryCount(Long id, int retryCount) {
        log.debug("Updating notification {} retry count to: {}", id, retryCount);
        
        jdbcClient.sql("""
            UPDATE notifications
            SET retry_count = ?
            WHERE notification_id = ?
        """)
        .params(retryCount, id)
        .update();
    }
    
    /**
     * Find all notifications
     */
    public List<Notification> findAll() {
        log.debug("Finding all notifications");
        
        return jdbcClient.sql("""
            SELECT notification_id, client_id, channel_type, recipient, subject, message_body,
                   status, retry_count, error_message, created_at, sent_at, updated_at, expires_at
            FROM notifications
            ORDER BY created_at DESC
        """)
        .query(this::mapRow)
        .list();
    }
    
    /**
     * Find notifications by status
     */
    public List<Notification> findByStatus(String status) {
        log.debug("Finding notifications with status: {}", status);
        
        return jdbcClient.sql("""
            SELECT notification_id, client_id, channel_type, recipient, subject, message_body,
                   status, retry_count, error_message, created_at, sent_at, updated_at, expires_at
            FROM notifications
            WHERE status = ?
            ORDER BY created_at DESC
        """)
        .param(status)
        .query(this::mapRow)
        .list();
    }
    
    /**
     * Cleanup expired messages (TTL enforcement from TZ 2.4)
     * Deletes messages that have expired and are not successfully sent
     */
    public int deleteExpiredNotifications() {
        String sql = "DELETE FROM notifications WHERE expires_at < NOW() AND status != 'SENT'";
        
        int deleted = jdbcClient.sql(sql).update();
        
        if (deleted > 0) {
            log.info("Cleaned up {} expired notifications", deleted);
        }
        
        return deleted;
    }
    
    /**
     * Find pending notifications that haven't expired
     */
    public List<Notification> findPendingNonExpired() {
        String sql = """
            SELECT notification_id, client_id, channel_type, recipient, subject, message_body,
                   status, retry_count, error_message, created_at, sent_at, updated_at, expires_at
            FROM notifications 
            WHERE status = 'PENDING' 
            AND (expires_at IS NULL OR expires_at > NOW())
            ORDER BY created_at ASC
            """;
        
        return jdbcClient.sql(sql)
            .query(this::mapRow)
            .list();
    }
    
    /**
     * Row mapper for Notification with TTL support
     */
    private Notification mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return Notification.builder()
            .notificationId(rs.getLong("notification_id"))
            .clientId((Integer) rs.getObject("client_id"))
            .channelType(rs.getString("channel_type"))
            .recipient(rs.getString("recipient"))
            .subject(rs.getString("subject"))
            .messageBody(rs.getString("message_body"))
            .status(rs.getString("status"))
            .retryCount(rs.getInt("retry_count"))
            .errorMessage(rs.getString("error_message"))
            .createdAt(rs.getTimestamp("created_at") != null ? 
                      rs.getTimestamp("created_at").toLocalDateTime() : null)
            .sentAt(rs.getTimestamp("sent_at") != null ? 
                   rs.getTimestamp("sent_at").toLocalDateTime() : null)
            .updatedAt(rs.getTimestamp("updated_at") != null ? 
                      rs.getTimestamp("updated_at").toLocalDateTime() : null)
            .expiresAt(rs.getTimestamp("expires_at") != null ? 
                      rs.getTimestamp("expires_at").toLocalDateTime() : null)
            .build();
    }
}
