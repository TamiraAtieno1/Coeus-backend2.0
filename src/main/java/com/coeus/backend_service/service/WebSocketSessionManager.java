package com.coeus.backend_service.service;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;
import java.util.HashSet;

/**
 * E. Session State Manager
 * Tracks active WebSocket sessions and their associated game rooms.
 * Manages user presence and connection state.
 */
@Service
public class WebSocketSessionManager {
    
    // Map: sessionId -> userId
    private final Map<String, String> sessionToUser = new ConcurrentHashMap<>();
    
    // Map: userId -> sessionId
    private final Map<String, String> userToSession = new ConcurrentHashMap<>();
    
    // Map: roomCode -> Set of userIds
    private final Map<String, Set<String>> roomParticipants = new ConcurrentHashMap<>();
    
    /**
     * Register a new WebSocket session.
     */
    public void registerSession(String sessionId, String userId) {
        sessionToUser.put(sessionId, userId);
        userToSession.put(userId, sessionId);
        System.out.println("Session registered: " + sessionId + " -> User: " + userId);
    }
    
    /**
     * Remove a session when disconnected.
     */
    public void removeSession(String sessionId) {
        String userId = sessionToUser.remove(sessionId);
        if (userId != null) {
            userToSession.remove(userId);
            // Remove from all rooms
            roomParticipants.values().forEach(participants -> participants.remove(userId));
            System.out.println("Session removed: " + sessionId + " -> User: " + userId);
        }
    }
    
    /**
     * Add a user to a game room.
     */
    public void joinRoom(String userId, String roomCode) {
        roomParticipants.computeIfAbsent(roomCode, k -> new HashSet<>()).add(userId);
        System.out.println("User " + userId + " joined room " + roomCode);
    }
    
    /**
     * Remove a user from a game room.
     */
    public void leaveRoom(String userId, String roomCode) {
        Set<String> participants = roomParticipants.get(roomCode);
        if (participants != null) {
            participants.remove(userId);
            if (participants.isEmpty()) {
                roomParticipants.remove(roomCode);
            }
        }
        System.out.println("User " + userId + " left room " + roomCode);
    }
    
    /**
     * Get all active users in a room.
     */
    public Set<String> getRoomParticipants(String roomCode) {
        return new HashSet<>(roomParticipants.getOrDefault(roomCode, new HashSet<>()));
    }
    
    /**
     * Check if a user is currently connected.
     */
    public boolean isUserOnline(String userId) {
        return userToSession.containsKey(userId);
    }
    
    /**
     * Get the session ID for a user.
     */
    public String getSessionId(String userId) {
        return userToSession.get(userId);
    }
    
    /**
     * Get total active connections.
     */
    public int getActiveConnectionCount() {
        return sessionToUser.size();
    }
    
    /**
     * Get all active room codes.
     */
    public Set<String> getActiveRooms() {
        return new HashSet<>(roomParticipants.keySet());
    }
}
