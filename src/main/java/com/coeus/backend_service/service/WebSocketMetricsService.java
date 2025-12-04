package com.coeus.backend_service.service;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * I. Performance Monitoring & Metrics
 * Tracks WebSocket performance metrics and connection statistics.
 */
@Service
public class WebSocketMetricsService {
    
    private final AtomicLong totalConnections = new AtomicLong(0);
    private final AtomicLong totalDisconnections = new AtomicLong(0);
    private final AtomicLong messagesSent = new AtomicLong(0);
    private final AtomicLong messagesReceived = new AtomicLong(0);
    private final AtomicLong errorCount = new AtomicLong(0);
    
    // Track message latency per room
    private final Map<String, Long> messageSendTimes = new ConcurrentHashMap<>();
    private final Map<String, Long> messageLatencies = new ConcurrentHashMap<>();
    
    /**
     * Record a new connection.
     */
    public void recordConnection() {
        totalConnections.incrementAndGet();
        logMetrics();
    }
    
    /**
     * Record a disconnection.
     */
    public void recordDisconnection() {
        totalDisconnections.incrementAndGet();
        logMetrics();
    }
    
    /**
     * Record a sent message.
     */
    public void recordMessageSent(String messageId) {
        messagesSent.incrementAndGet();
        messageSendTimes.put(messageId, System.currentTimeMillis());
    }
    
    /**
     * Record a received message.
     */
    public void recordMessageReceived() {
        messagesReceived.incrementAndGet();
    }
    
    /**
     * Record message acknowledgment and calculate latency.
     */
    public void recordMessageAck(String messageId) {
        Long sendTime = messageSendTimes.remove(messageId);
        if (sendTime != null) {
            long latency = System.currentTimeMillis() - sendTime;
            messageLatencies.put(messageId, latency);
            System.out.println("Message latency: " + latency + "ms");
        }
    }
    
    /**
     * Record an error.
     */
    public void recordError() {
        errorCount.incrementAndGet();
    }
    
    /**
     * Get current metrics.
     */
    public Map<String, Object> getMetrics() {
        long activeConnections = totalConnections.get() - totalDisconnections.get();
        
        return Map.of(
            "activeConnections", activeConnections,
            "totalConnections", totalConnections.get(),
            "totalDisconnections", totalDisconnections.get(),
            "messagesSent", messagesSent.get(),
            "messagesReceived", messagesReceived.get(),
            "errorCount", errorCount.get(),
            "averageLatency", calculateAverageLatency()
        );
    }
    
    /**
     * Calculate average message latency.
     */
    private double calculateAverageLatency() {
        if (messageLatencies.isEmpty()) {
            return 0.0;
        }
        return messageLatencies.values().stream()
            .mapToLong(Long::longValue)
            .average()
            .orElse(0.0);
    }
    
    /**
     * Log current metrics.
     */
    private void logMetrics() {
        long active = totalConnections.get() - totalDisconnections.get();
        System.out.println("WebSocket Metrics - Active: " + active + 
                         ", Total Connections: " + totalConnections.get() +
                         ", Messages Sent: " + messagesSent.get());
    }
    
    /**
     * Reset all metrics.
     */
    public void resetMetrics() {
        totalConnections.set(0);
        totalDisconnections.set(0);
        messagesSent.set(0);
        messagesReceived.set(0);
        errorCount.set(0);
        messageSendTimes.clear();
        messageLatencies.clear();
    }
}
