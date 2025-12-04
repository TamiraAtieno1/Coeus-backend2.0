# Real-Time Quiz API - Postman Collection

## Complete API Endpoints for Testing

### Base URL: `http://localhost:8080`

---

## 1. User Management

### Register User
```
POST /api/users/register
Content-Type: application/json

{
  "username": "player1",
  "password": "password123"
}
```

**Response 201:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "player1",
  "password": "password123",
  "lastLoginTimestamp": 1701234567890
}
```

### Login User
```
POST /api/users/login
Content-Type: application/json

{
  "username": "player1",
  "password": "password123"
}
```

---

## 2. Game Room Management

### Create Room
```
POST /api/rooms/create/{userId}

Example: POST /api/rooms/create/550e8400-e29b-41d4-a716-446655440000
```

**Response 201:**
```json
{
  "roomCode": "F3K9LM",
  "creatorUserId": "550e8400-e29b-41d4-a716-446655440000",
  "players": ["550e8400-e29b-41d4-a716-446655440000"],
  "maxPlayers": 4,
  "gameStarted": false,
  "creationTimestamp": 1701234567890
}
```

### Join Room
```
POST /api/rooms/join
Content-Type: application/json

{
  "roomCode": "F3K9LM",
  "userId": "660e8400-e29b-41d4-a716-446655440001"
}
```

### List All Rooms
```
GET /api/rooms
```

---

## 3. Game Session

### Start Game Session
```
POST /api/game/{roomCode}/start?creatorUserId={userId}

Example: POST /api/game/F3K9LM/start?creatorUserId=550e8400-e29b-41d4-a716-446655440000
```

**Response 200:**
```json
{
  "roomCode": "F3K9LM",
  "questionIds": [1, 5, 3, 8, 2, 9, 4, 7, 6, 10],
  "currentQuestionIndex": 0,
  "questionStartTime": 1701234567890,
  "status": "RUNNING",
  "playerStatuses": {
    "550e8400-e29b-41d4-a716-446655440000": {
      "score": 0,
      "correctAnswers": 0,
      "questionsAnswered": 0,
      "answers": []
    }
  }
}
```

### Get Session Status
```
GET /api/game/{roomCode}/status
```

---

## 4. Real-Time Quiz ⭐

### Start Real-Time Quiz
```
POST /api/quiz/{roomCode}/start

Example: POST /api/quiz/F3K9LM/start
```

**Response 200:**
```json
{
  "status": "started",
  "roomCode": "F3K9LM",
  "message": "Real-time quiz started successfully"
}
```

**WebSocket Broadcasts:**
- `QUIZ_STARTED` event to all players
- `NEW_QUESTION` event with first question

### Submit Answer
```
POST /api/quiz/answer
Content-Type: application/json

{
  "roomCode": "F3K9LM",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "questionId": 1,
  "answer": "Paris",
  "timeTaken": 5432
}
```

**Response 200:**
```json
{
  "success": true,
  "correct": true,
  "points": 145
}
```

**Response 400 (Wrong):**
```json
{
  "success": true,
  "correct": false,
  "points": 0
}
```

**Response 400 (Too Late):**
```json
{
  "success": false,
  "reason": "TIME_EXPIRED"
}
```

### Get Live Leaderboard
```
GET /api/quiz/{roomCode}/leaderboard

Example: GET /api/quiz/F3K9LM/leaderboard
```

**Response 200:**
```json
{
  "roomCode": "F3K9LM",
  "leaderboard": [
    {
      "userId": "550e8400-e29b-41d4-a716-446655440000",
      "score": 1245,
      "correctAnswers": 9,
      "totalAnswers": 10,
      "accuracy": 90.0
    },
    {
      "userId": "660e8400-e29b-41d4-a716-446655440001",
      "score": 1180,
      "correctAnswers": 9,
      "totalAnswers": 10,
      "accuracy": 90.0
    }
  ],
  "timestamp": 1701234567890
}
```

---

## 5. WebSocket Monitoring

### Get WebSocket Metrics
```
GET /api/websocket/metrics
```

**Response:**
```json
{
  "activeConnections": 5,
  "totalConnections": 23,
  "messagesSent": 145,
  "messagesReceived": 132,
  "errorCount": 2,
  "averageLatency": 45.3
}
```

### WebSocket Health Check
```
GET /api/websocket/health
```

---

## WebSocket Events

### Subscribe to Game Status
```
Topic: /topic/game/{roomCode}/status
```

**Events:**
- `QUIZ_STARTED` - Quiz begins
- `NEW_QUESTION` - New question available
- `TIME_UPDATE` - Countdown timer update
- `QUESTION_TIMEOUT` - Time's up
- `ANSWER_STATS` - Live answer statistics
- `QUIZ_FINISHED` - Final leaderboard

### Subscribe to Personal Feedback
```
Topic: /user/{userId}/queue/feedback
```

**Events:**
- `ANSWER_RESULT` - Your answer result with points

---

## Testing Sequence

1. **Register 3 users** → Save their IDs
2. **Create room** (user1) → Save roomCode
3. **Join room** (user2, user3)
4. **Start game session** → Creates questions
5. **Start real-time quiz** → Begins automatic progression
6. **Submit answers** (all users with different speeds)
7. **Get live leaderboard** → Check rankings
8. Wait for 10 questions
9. **View final rankings** from WebSocket event

---

## Timing & Scoring

- **Question Duration**: 30 seconds
- **Base Points**: 100 (for correct answer)
- **Speed Bonus**: 0-50 points (faster = more points)
  - 0-10 sec: +40-50 points
  - 10-20 sec: +20-40 points
  - 20-30 sec: +0-20 points
- **Wrong Answer**: 0 points
- **No Answer**: 0 points

---

## Error Codes

- **200 OK** - Success
- **201 Created** - Resource created
- **400 Bad Request** - Invalid input
- **401 Unauthorized** - Authentication failed
- **403 Forbidden** - Not allowed (e.g., not room creator)
- **404 Not Found** - Resource not found
- **409 Conflict** - Username already exists
- **500 Internal Server Error** - Server error

---

## Import to Postman

1. Create new Collection: "Coeus Real-Time Quiz"
2. Add requests following the structure above
3. Use Environment Variables:
   - `baseUrl`: http://localhost:8080
   - `roomCode`: (set after creating room)
   - `userId1`, `userId2`, `userId3`: (set after registration)
4. Test the complete flow!

🎮 Happy Testing!
