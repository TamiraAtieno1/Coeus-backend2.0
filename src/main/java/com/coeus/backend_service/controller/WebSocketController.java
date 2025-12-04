package com.coeus.backend_service.controller;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.util.Map;

/**
 * WebSocket Controller to handle incoming STOMP messages from clients.
 * 
 * CLIENT INTEGRATION:
 * - Clients send messages to /app/game/{roomCode}/action
 * - Server broadcasts responses to /topic/game/{roomCode}/status
 */
@Controller
public class WebSocketController {

    /**
     * Handles incoming messages from clients for a specific game room.
     * 
     * Client sends to: /app/game/{roomCode}/action
     * Server broadcasts to: /topic/game/{roomCode}/status
     * 
     * @param roomCode The game room code from the URL path.
     * @param message The message payload from the client.
     * @return The response to broadcast to all subscribers.
     */
    @MessageMapping("/game/{roomCode}/action")
    @SendTo("/topic/game/{roomCode}/status")
    public Map<String, Object> handleGameAction(
            @DestinationVariable String roomCode,
            Map<String, Object> message) {
        
        System.out.println("Received action for room " + roomCode + ": " + message);
        
        // Process the action (e.g., submit answer, ready up, etc.)
        String action = (String) message.get("action");
        String userId = (String) message.get("userId");
        
        // Return a response to broadcast to all subscribers
        return Map.of(
            "roomCode", roomCode,
            "action", action,
            "userId", userId,
            "timestamp", System.currentTimeMillis(),
            "status", "processed"
        );
    }
    
    /**
     * Echo endpoint for testing WebSocket connectivity.
     * 
     * Client sends to: /app/echo
     * Server responds to: /topic/echo
     */
    @MessageMapping("/echo")
    @SendTo("/topic/echo")
    public Map<String, Object> echo(Map<String, Object> message) {
        System.out.println("Echo received: " + message);
        return Map.of(
            "echo", message,
            "timestamp", System.currentTimeMillis()
        );
    }
}
