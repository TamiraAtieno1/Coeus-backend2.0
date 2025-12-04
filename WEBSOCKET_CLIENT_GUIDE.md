# WebSocket Client Integration Guide

## Overview
This guide explains how to connect a Java client (JavaFX, Spring, or plain Java) to the Coeus Backend WebSocket server.

---

## 1. WebSocket Client Implementation

### A. Add Dependencies (Gradle)

```gradle
dependencies {
    implementation 'org.springframework:spring-websocket:6.1.0'
    implementation 'org.springframework:spring-messaging:6.1.0'
    implementation 'org.glassfish.tyrus.bundles:tyrus-standalone-client:2.1.3'
}
```

### Or Maven

```xml
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-websocket</artifactId>
    <version>6.1.0</version>
</dependency>
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-messaging</artifactId>
    <version>6.1.0</version>
</dependency>
```

---

## 2. Connection Management

### Basic Java STOMP Client Example

```java
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

public class GameWebSocketClient {
    
    private WebSocketStompClient stompClient;
    private StompSession stompSession;
    private final String serverUrl = "ws://localhost:8080/ws";
    
    // Initialize the client
    public void connect() {
        StandardWebSocketClient webSocketClient = new StandardWebSocketClient();
        this.stompClient = new WebSocketStompClient(webSocketClient);
        this.stompClient.setMessageConverter(new MappingJackson2MessageConverter());
        
        StompSessionHandler sessionHandler = new MyStompSessionHandler();
        this.stompSession = stompClient.connectAsync(serverUrl, sessionHandler).get();
    }
    
    // Disconnect from server
    public void disconnect() {
        if (stompSession != null && stompSession.isConnected()) {
            stompSession.disconnect();
        }
    }
    
    // Handle connection failures
    private class MyStompSessionHandler extends StompSessionHandlerAdapter {
        
        @Override
        public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
            System.out.println("Connected to WebSocket server!");
        }
        
        @Override
        public void handleException(StompSession session, StompCommand command, 
                                     StompHeaders headers, byte[] payload, Throwable exception) {
            System.err.println("WebSocket error: " + exception.getMessage());
        }
        
        @Override
        public void handleTransportError(StompSession session, Throwable exception) {
            System.err.println("Transport error: " + exception.getMessage());
            // Implement reconnection logic here
        }
    }
}
```

---

## 3. Subscription Handlers

### Subscribe to Game Status Updates

```java
public void subscribeToGameStatus(String roomCode) {
    String destination = "/topic/game/" + roomCode + "/status";
    
    stompSession.subscribe(destination, new StompFrameHandler() {
        @Override
        public Type getPayloadType(StompHeaders headers) {
            return Map.class;
        }
        
        @Override
        public void handleFrame(StompHeaders headers, Object payload) {
            Map<String, Object> gameStatus = (Map<String, Object>) payload;
            System.out.println("Game status update: " + gameStatus);
            
            // Update UI on JavaFX thread
            Platform.runLater(() -> {
                updateGameUI(gameStatus);
            });
        }
    });
}
```

### Subscribe to User-Specific Feedback

```java
public void subscribeToUserFeedback(String userId) {
    String destination = "/user/" + userId + "/queue/feedback";
    
    stompSession.subscribe(destination, new StompFrameHandler() {
        @Override
        public Type getPayloadType(StompHeaders headers) {
            return Map.class;
        }
        
        @Override
        public void handleFrame(StompHeaders headers, Object payload) {
            Map<String, Object> feedback = (Map<String, Object>) payload;
            System.out.println("Personal feedback: " + feedback);
            
            // Update UI on JavaFX thread
            Platform.runLater(() -> {
                showFeedback(feedback);
            });
        }
    });
}
```

---

## 4. Message Dispatcher (JavaFX Integration)

### Thread-Safe UI Updates

```java
import javafx.application.Platform;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

public class WebSocketMessageDispatcher {
    
    private final ConcurrentLinkedQueue<Map<String, Object>> messageQueue;
    private final Map<String, Consumer<Map<String, Object>>> handlers;
    
    public WebSocketMessageDispatcher() {
        this.messageQueue = new ConcurrentLinkedQueue<>();
        this.handlers = new HashMap<>();
    }
    
    // Register a handler for a specific message type
    public void registerHandler(String messageType, Consumer<Map<String, Object>> handler) {
        handlers.put(messageType, handler);
    }
    
    // Called from WebSocket thread
    public void dispatchMessage(Map<String, Object> message) {
        String messageType = (String) message.get("eventType");
        
        // Push to JavaFX thread
        Platform.runLater(() -> {
            Consumer<Map<String, Object>> handler = handlers.get(messageType);
            if (handler != null) {
                handler.accept(message);
            }
        });
    }
}
```

### Usage in JavaFX Controller

```java
public class GameController {
    
    private GameWebSocketClient wsClient;
    private WebSocketMessageDispatcher dispatcher;
    
    @FXML
    public void initialize() {
        wsClient = new GameWebSocketClient();
        dispatcher = new WebSocketMessageDispatcher();
        
        // Register handlers
        dispatcher.registerHandler("GAME_STARTED", this::onGameStarted);
        dispatcher.registerHandler("QUESTION_UPDATE", this::onNewQuestion);
        dispatcher.registerHandler("PLAYER_JOINED", this::onPlayerJoined);
        
        // Connect to WebSocket
        wsClient.connect();
        wsClient.subscribeToGameStatus("ABC123");
    }
    
    private void onGameStarted(Map<String, Object> data) {
        // Already on JavaFX thread - safe to update UI
        startButton.setDisable(true);
        gameLabel.setText("Game Started!");
    }
    
    private void onNewQuestion(Map<String, Object> data) {
        String questionText = (String) data.get("questionText");
        questionLabel.setText(questionText);
    }
    
    private void onPlayerJoined(Map<String, Object> data) {
        String userId = (String) data.get("userId");
        playersList.getItems().add(userId);
    }
}
```

---

## 5. Sending Messages to Server

```java
public void sendGameAction(String roomCode, String action, String userId) {
    String destination = "/app/game/" + roomCode + "/action";
    
    Map<String, Object> payload = Map.of(
        "action", action,
        "userId", userId,
        "timestamp", System.currentTimeMillis()
    );
    
    stompSession.send(destination, payload);
}

// Example: Submit an answer
public void submitAnswer(String roomCode, String userId, String answer) {
    sendGameAction(roomCode, "SUBMIT_ANSWER", userId);
}
```

---

## 6. Complete Integration Example

```java
public class GameClient {
    
    public static void main(String[] args) throws Exception {
        // 1. Create client
        GameWebSocketClient client = new GameWebSocketClient();
        
        // 2. Connect to server
        client.connect();
        
        // 3. Subscribe to topics
        String roomCode = "ABC123";
        String userId = "user-uuid-here";
        
        client.subscribeToGameStatus(roomCode);
        client.subscribeToUserFeedback(userId);
        
        // 4. Send a message
        Thread.sleep(1000); // Wait for connection
        client.sendGameAction(roomCode, "PLAYER_READY", userId);
        
        // Keep running
        Thread.sleep(60000);
        
        // 5. Disconnect
        client.disconnect();
    }
}
```

---

## Available Endpoints

### Subscribe (Client → Server)
- `/topic/game/{roomCode}/status` - Game state updates
- `/user/{userId}/queue/feedback` - Personal feedback
- `/topic/rooms/{roomCode}/updates` - Room lobby updates
- `/topic/echo` - Test echo endpoint

### Send (Client → Server)
- `/app/game/{roomCode}/action` - Game actions
- `/app/echo` - Test echo

---

## Testing WebSocket Connection

Use the echo endpoint to test connectivity:

```java
client.subscribe("/topic/echo", handler);
client.send("/app/echo", Map.of("test", "hello"));
```

You should receive the same message back with a timestamp.
