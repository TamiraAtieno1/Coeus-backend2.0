/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.coeus.backend_service.service;

/**
 *
 * @author ADMIN
 */
import com.coeus.backend_service.model.GameSession;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Service dedicated to sending real-time updates to WebSocket clients using STOMP.
 * 
 * CLIENT INTEGRATION GUIDE:
 * ========================
 * 
 * 1. STOMP Client Library:
 *    - For JavaFX: Use org.springframework:spring-websocket + org.springframework:spring-messaging
 *    - Add to pom.xml or build.gradle
 * 
 * 2. Connection Endpoint:
 *    - WebSocket URL: ws://localhost:8080/ws
 *    - With SockJS: http://localhost:8080/ws
 * 
 * 3. Subscribe to Topics:
 *    - Game status: /topic/game/{roomCode}/status
 *    - Personal feedback: /user/{userId}/queue/feedback
 *    - Room updates: /topic/rooms/{roomCode}/updates
 * 
 * 4. Send Messages:
 *    - Prefix: /app/game/{roomCode}/action
 */
@Service
public class GameMessagingService {

    private final SimpMessagingTemplate messagingTemplate;

    public GameMessagingService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }
    
    // --- Public Subscription Destinations ---
    
    // Players subscribe here to get game state, question, and score updates
    private static final String GAME_UPDATES_DESTINATION = "/topic/rooms/%s/updates";
    
    // Game status updates (recommended for client subscription)
    private static final String GAME_STATUS_DESTINATION = "/topic/game/%s/status";
    
    // User-specific feedback queue
    private static final String USER_FEEDBACK_QUEUE = "/queue/feedback";

    // --- Sending Methods ---

    /**
     * Sends the full current GameSession state to all subscribers of a room.
     * @param session The GameSession object to send.
     */
    public void sendGameUpdate(GameSession session) {
        String destination = String.format(GAME_UPDATES_DESTINATION, session.getRoomCode());
        // In a real application, you would map this to a DTO to hide the correct answers.
        messagingTemplate.convertAndSend(destination, session); 
        
        System.out.println("WebSocket: Sent game update to " + destination + " (Status: " + session.getStatus() + ")");
    }

    /**
     * Sends a simple message to all subscribers of a room when a player joins or leaves.
     * @param roomCode The room code.
     * @param message The map of data to send (e.g., {"eventType": "PLAYER_JOINED", "userId": "..."}).
     */
    public void sendLobbyUpdate(String roomCode, Map<String, Object> message) {
        String destination = String.format(GAME_UPDATES_DESTINATION, roomCode);
        messagingTemplate.convertAndSend(destination, message);
    }
    
    /**
     * Sends game status update to all subscribers of a specific game room.
     * Client subscription: /topic/game/{roomCode}/status
     * @param roomCode The room code.
     * @param statusData The status data to broadcast.
     */
    public void sendGameStatus(String roomCode, Map<String, Object> statusData) {
        String destination = String.format(GAME_STATUS_DESTINATION, roomCode);
        messagingTemplate.convertAndSend(destination, statusData);
        System.out.println("WebSocket: Sent game status to " + destination);
    }
    
    /**
     * Sends a personalized message to a specific user.
     * Client subscription: /user/{userId}/queue/feedback
     * @param userId The user ID to send the message to.
     * @param feedback The feedback message (e.g., answer result, score update).
     */
    public void sendUserFeedback(String userId, Map<String, Object> feedback) {
        messagingTemplate.convertAndSendToUser(userId, USER_FEEDBACK_QUEUE, feedback);
        System.out.println("WebSocket: Sent personal feedback to user " + userId);
    }
    
    /**
     * Broadcasts a connection event (player joined/left).
     * @param roomCode The room code.
     * @param eventType "PLAYER_JOINED" or "PLAYER_LEFT".
     * @param userId The user ID.
     */
    public void broadcastConnectionEvent(String roomCode, String eventType, String userId) {
        Map<String, Object> event = Map.of(
            "eventType", eventType,
            "userId", userId,
            "timestamp", System.currentTimeMillis()
        );
        sendGameStatus(roomCode, event);
    }
}
