package com.coeus.backend_service.model;

import java.util.HashMap;
import java.util.Map;

/**
 * G. Message Queue & Buffering
 * Buffers messages for offline users and delivers when they reconnect.
 */
public class MessageBuffer {
    
    // Map: userId -> List of pending messages
    private final Map<String, java.util.Queue<Map<String, Object>>> userMessageQueue;
    
    // Maximum messages to buffer per user
    private static final int MAX_BUFFER_SIZE = 50;
    
    public MessageBuffer() {
        this.userMessageQueue = new HashMap<>();
    }
    
    /**
     * Add a message to the buffer for offline user.
     */
    public synchronized void bufferMessage(String userId, Map<String, Object> message) {
        java.util.Queue<Map<String, Object>> queue = 
            userMessageQueue.computeIfAbsent(userId, k -> new java.util.LinkedList<>());
        
        if (queue.size() < MAX_BUFFER_SIZE) {
            message.put("buffered", true);
            message.put("bufferTime", System.currentTimeMillis());
            queue.offer(message);
            System.out.println("Message buffered for user: " + userId);
        } else {
            System.out.println("Buffer full for user: " + userId + ", message dropped");
        }
    }
    
    /**
     * Retrieve all buffered messages for a user.
     */
    public synchronized java.util.List<Map<String, Object>> getBufferedMessages(String userId) {
        java.util.Queue<Map<String, Object>> queue = userMessageQueue.remove(userId);
        if (queue != null) {
            System.out.println("Delivering " + queue.size() + " buffered messages to " + userId);
            return new java.util.ArrayList<>(queue);
        }
        return new java.util.ArrayList<>();
    }
    
    /**
     * Clear all buffered messages for a user.
     */
    public synchronized void clearBuffer(String userId) {
        userMessageQueue.remove(userId);
    }
    
    /**
     * Get buffer size for a user.
     */
    public synchronized int getBufferSize(String userId) {
        java.util.Queue<Map<String, Object>> queue = userMessageQueue.get(userId);
        return queue != null ? queue.size() : 0;
    }
}
