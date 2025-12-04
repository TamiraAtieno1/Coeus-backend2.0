package com.coeus.backend_service.service;

import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * F. Heartbeat & Reconnection Handler
 * Monitors connection health and handles automatic reconnection logic.
 */
@Service
public class WebSocketHeartbeatService {
    
    private final WebSocketSessionManager sessionManager;
    private final GameMessagingService messagingService;
    
    // Track last activity time for each session
    private final Map<String, Long> sessionActivity = new ConcurrentHashMap<>();
    
    // Timeout threshold (30 seconds)
    private static final long TIMEOUT_THRESHOLD = 30000;
    
    public WebSocketHeartbeatService(WebSocketSessionManager sessionManager, 
                                     GameMessagingService messagingService) {
        this.sessionManager = sessionManager;
        this.messagingService = messagingService;
    }
    
    /**
     * Update activity timestamp for a session.
     */
    public void recordActivity(String sessionId) {
        sessionActivity.put(sessionId, System.currentTimeMillis());
    }
    
    /**
     * Periodic heartbeat check (runs every 10 seconds).
     */
    @Scheduled(fixedRate = 10000)
    public void checkHeartbeats() {
        long currentTime = System.currentTimeMillis();
        
        sessionActivity.entrySet().removeIf(entry -> {
            String sessionId = entry.getKey();
            long lastActivity = entry.getValue();
            
            if (currentTime - lastActivity > TIMEOUT_THRESHOLD) {
                System.out.println("Session timeout detected: " + sessionId);
                sessionManager.removeSession(sessionId);
                return true;
            }
            return false;
        });
    }
    
    /**
     * Send heartbeat ping to all connected clients.
     */
    public void sendHeartbeatPing(String roomCode) {
        Map<String, Object> ping = Map.of(
            "type", "HEARTBEAT",
            "timestamp", System.currentTimeMillis()
        );
        messagingService.sendGameStatus(roomCode, ping);
    }
}
