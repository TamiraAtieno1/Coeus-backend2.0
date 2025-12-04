package com.coeus.backend_service.service;

import com.coeus.backend_service.model.MessageBuffer;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

/**
 * H. Error Handling & Retry Logic
 * Handles message delivery failures and implements retry mechanisms.
 */
@Service
public class WebSocketErrorHandler {
    
    private final GameMessagingService messagingService;
    private final WebSocketSessionManager sessionManager;
    private final MessageBuffer messageBuffer;
    
    // Maximum retry attempts
    private static final int MAX_RETRIES = 3;
    
    public WebSocketErrorHandler(GameMessagingService messagingService,
                                  WebSocketSessionManager sessionManager) {
        this.messagingService = messagingService;
        this.sessionManager = sessionManager;
        this.messageBuffer = new MessageBuffer();
    }
    
    /**
     * Send message with retry logic.
     */
    public void sendWithRetry(String userId, Map<String, Object> message) {
        int attempts = 0;
        boolean sent = false;
        
        while (attempts < MAX_RETRIES && !sent) {
            try {
                if (sessionManager.isUserOnline(userId)) {
                    messagingService.sendUserFeedback(userId, message);
                    sent = true;
                    System.out.println("Message sent to " + userId + " on attempt " + (attempts + 1));
                } else {
                    // User offline, buffer the message
                    messageBuffer.bufferMessage(userId, message);
                    sent = true;
                }
            } catch (Exception e) {
                attempts++;
                System.err.println("Send attempt " + attempts + " failed for user " + userId + ": " + e.getMessage());
                
                if (attempts < MAX_RETRIES) {
                    try {
                        Thread.sleep(1000 * attempts); // Exponential backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
        
        if (!sent) {
            // All retries failed, buffer for later
            messageBuffer.bufferMessage(userId, message);
            System.err.println("All retries failed for user " + userId + ", message buffered");
        }
    }
    
    /**
     * Deliver buffered messages when user reconnects.
     */
    public void deliverBufferedMessages(String userId) {
        List<Map<String, Object>> buffered = messageBuffer.getBufferedMessages(userId);
        
        for (Map<String, Object> message : buffered) {
            try {
                messagingService.sendUserFeedback(userId, message);
            } catch (Exception e) {
                System.err.println("Failed to deliver buffered message: " + e.getMessage());
            }
        }
    }
    
    /**
     * Handle broadcast errors.
     */
    public void handleBroadcastError(String roomCode, Map<String, Object> message, Exception error) {
        System.err.println("Broadcast error for room " + roomCode + ": " + error.getMessage());
        
        // Attempt to send to individual users
        for (String userId : sessionManager.getRoomParticipants(roomCode)) {
            sendWithRetry(userId, message);
        }
    }
}
