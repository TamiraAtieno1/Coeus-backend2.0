package com.coeus.backend_service.config;

import com.coeus.backend_service.service.WebSocketMetricsService;
import com.coeus.backend_service.service.WebSocketSessionManager;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

/**
 * WebSocket Event Listener to handle connection lifecycle events.
 * Tracks when clients connect and disconnect from the WebSocket server.
 * Integrated with Session Manager and Metrics Service.
 */
@Component
public class WebSocketEventListener {

    private final WebSocketSessionManager sessionManager;
    private final WebSocketMetricsService metricsService;
    
    public WebSocketEventListener(WebSocketSessionManager sessionManager,
                                   WebSocketMetricsService metricsService) {
        this.sessionManager = sessionManager;
        this.metricsService = metricsService;
    }

    /**
     * Handles WebSocket connection events.
     * Fired when a client successfully establishes a WebSocket connection.
     */
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        
        System.out.println("WebSocket Connected: Session ID = " + sessionId);
        
        // Extract user information from headers if available
        String userId = headerAccessor.getFirstNativeHeader("userId");
        if (userId != null) {
            sessionManager.registerSession(sessionId, userId);
        }
        
        // Record metrics
        metricsService.recordConnection();
    }

    /**
     * Handles WebSocket disconnection events.
     * Fired when a client closes the WebSocket connection.
     */
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        
        System.out.println("WebSocket Disconnected: Session ID = " + sessionId);
        
        // Clean up session
        sessionManager.removeSession(sessionId);
        
        // Record metrics
        metricsService.recordDisconnection();
    }
}
