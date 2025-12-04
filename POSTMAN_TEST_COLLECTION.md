# 🧪 Complete Postman Test Collection

## Base Configuration

**Base URL:** `http://localhost:8080`

**Environment Variables to Create:**
- `baseUrl`: `http://localhost:8080`
- `userId1`: (will be set after Step 1)
- `userId2`: (will be set after Step 2)
- `userId3`: (will be set after Step 3)
- `roomCode`: (will be set after Step 4)

---

## Test Sequence

### 1️⃣ Register Player 1

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/users/register`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (raw JSON):**
```json
{
  "username": "alice",
  "password": "pass123"
}
```

**Expected Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "alice",
  "password": "pass123",
  "lastLoginTimestamp": 1701234567890
}
```

**Postman Test Script (Tests tab):**
```javascript
pm.test("Status code is 201", function () {
    pm.response.to.have.status(201);
});

pm.test("Response has user ID", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.id).to.exist;
    pm.environment.set("userId1", jsonData.id);
});

console.log("User 1 ID:", pm.environment.get("userId1"));
```

---

### 2️⃣ Register Player 2

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/users/register`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (raw JSON):**
```json
{
  "username": "bob",
  "password": "pass123"
}
```

**Expected Response (201 Created):**
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "username": "bob",
  "password": "pass123",
  "lastLoginTimestamp": 1701234567891
}
```

**Postman Test Script:**
```javascript
pm.test("Status code is 201", function () {
    pm.response.to.have.status(201);
});

var jsonData = pm.response.json();
pm.environment.set("userId2", jsonData.id);
console.log("User 2 ID:", pm.environment.get("userId2"));
```

---

### 3️⃣ Register Player 3

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/users/register`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (raw JSON):**
```json
{
  "username": "charlie",
  "password": "pass123"
}
```

**Expected Response (201 Created):**
```json
{
  "id": "770e8400-e29b-41d4-a716-446655440002",
  "username": "charlie",
  "password": "pass123",
  "lastLoginTimestamp": 1701234567892
}
```

**Postman Test Script:**
```javascript
pm.test("Status code is 201", function () {
    pm.response.to.have.status(201);
});

var jsonData = pm.response.json();
pm.environment.set("userId3", jsonData.id);
console.log("User 3 ID:", pm.environment.get("userId3"));
```

---

### 4️⃣ Login Player 1 (Optional - to verify)

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/users/login`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (raw JSON):**
```json
{
  "username": "alice",
  "password": "pass123"
}
```

**Expected Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "alice",
  "password": "pass123",
  "lastLoginTimestamp": 1701234567890
}
```

**Error Response (401 Unauthorized):**
```
(empty body)
```

---

### 5️⃣ Create Game Room

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/rooms/create/{{userId1}}`  
**Headers:** None required  
**Request Body:** None

**Expected Response (201 Created):**
```json
{
  "roomCode": "F3K9LM",
  "creatorUserId": "550e8400-e29b-41d4-a716-446655440000",
  "players": [
    "550e8400-e29b-41d4-a716-446655440000"
  ],
  "maxPlayers": 4,
  "gameStarted": false,
  "creationTimestamp": 1701234567890
}
```

**Postman Test Script:**
```javascript
pm.test("Status code is 201", function () {
    pm.response.to.have.status(201);
});

pm.test("Room created with valid code", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.roomCode).to.exist;
    pm.expect(jsonData.roomCode.length).to.equal(6);
    pm.environment.set("roomCode", jsonData.roomCode);
});

console.log("Room Code:", pm.environment.get("roomCode"));
```

---

### 6️⃣ Player 2 Joins Room

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/rooms/join`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (raw JSON):**
```json
{
  "roomCode": "{{roomCode}}",
  "userId": "{{userId2}}"
}
```

**Expected Response (200 OK):**
```json
{
  "roomCode": "F3K9LM",
  "creatorUserId": "550e8400-e29b-41d4-a716-446655440000",
  "players": [
    "550e8400-e29b-41d4-a716-446655440000",
    "660e8400-e29b-41d4-a716-446655440001"
  ],
  "maxPlayers": 4,
  "gameStarted": false,
  "creationTimestamp": 1701234567890
}
```

**Postman Test Script:**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Player 2 joined successfully", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.players).to.include(pm.environment.get("userId2"));
});
```

---

### 7️⃣ Player 3 Joins Room

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/rooms/join`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (raw JSON):**
```json
{
  "roomCode": "{{roomCode}}",
  "userId": "{{userId3}}"
}
```

**Expected Response (200 OK):**
```json
{
  "roomCode": "F3K9LM",
  "creatorUserId": "550e8400-e29b-41d4-a716-446655440000",
  "players": [
    "550e8400-e29b-41d4-a716-446655440000",
    "660e8400-e29b-41d4-a716-446655440001",
    "770e8400-e29b-41d4-a716-446655440002"
  ],
  "maxPlayers": 4,
  "gameStarted": false,
  "creationTimestamp": 1701234567890
}
```

**Error Response (404 Not Found):**
```
(empty body with 404 status) - Room full or doesn't exist
```

---

### 8️⃣ List All Available Rooms

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/rooms`  
**Headers:** None  
**Request Body:** None

**Expected Response (200 OK):**
```json
[
  {
    "roomCode": "F3K9LM",
    "creatorUserId": "550e8400-e29b-41d4-a716-446655440000",
    "players": [
      "550e8400-e29b-41d4-a716-446655440000",
      "660e8400-e29b-41d4-a716-446655440001",
      "770e8400-e29b-41d4-a716-446655440002"
    ],
    "maxPlayers": 4,
    "gameStarted": false,
    "creationTimestamp": 1701234567890
  }
]
```

---

### 9️⃣ Start Game Session

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/game/{{roomCode}}/start?creatorUserId={{userId1}}`  
**Headers:** None  
**Request Body:** None

**Expected Response (200 OK):**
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
    },
    "660e8400-e29b-41d4-a716-446655440001": {
      "score": 0,
      "correctAnswers": 0,
      "questionsAnswered": 0,
      "answers": []
    },
    "770e8400-e29b-41d4-a716-446655440002": {
      "score": 0,
      "correctAnswers": 0,
      "questionsAnswered": 0,
      "answers": []
    }
  }
}
```

**Error Response (403 Forbidden):**
```
"Only the creator can start the game or room not found"
```

**Postman Test Script:**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Game session created", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.status).to.equal("RUNNING");
    pm.expect(jsonData.questionIds.length).to.equal(10);
});
```

---

### 🔟 Get Game Session Status

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/game/{{roomCode}}/status`  
**Headers:** None  
**Request Body:** None

**Expected Response (200 OK):**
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

---

### 1️⃣1️⃣ Start Real-Time Quiz ⭐

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/quiz/{{roomCode}}/start`  
**Headers:** None  
**Request Body:** None

**Expected Response (200 OK):**
```json
{
  "status": "started",
  "roomCode": "F3K9LM",
  "message": "Real-time quiz started successfully"
}
```

**What Happens After:**
- WebSocket broadcasts `QUIZ_STARTED` event to all connected players
- First question automatically sent via WebSocket
- 30-second timer begins
- Questions auto-advance every 30 seconds

**Postman Test Script:**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Quiz started", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.status).to.equal("started");
});

console.log("🎮 Real-time quiz started! Questions will auto-advance every 30 seconds.");
```

---

### 1️⃣2️⃣ Submit Answer - Player 1 (Fast - 5 seconds)

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/quiz/answer`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (raw JSON):**
```json
{
  "roomCode": "{{roomCode}}",
  "userId": "{{userId1}}",
  "questionId": 1,
  "answer": "Paris",
  "timeTaken": 5000
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "correct": true,
  "points": 148
}
```

**Score Breakdown:**
- Base: 100 points
- Speed bonus: 48 points (answered in 5 seconds)
- **Total: 148 points**

**Postman Test Script:**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Answer submitted successfully", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.success).to.be.true;
});

console.log("Player 1 scored:", pm.response.json().points, "points");
```

---

### 1️⃣3️⃣ Submit Answer - Player 2 (Medium - 15 seconds)

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/quiz/answer`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (raw JSON):**
```json
{
  "roomCode": "{{roomCode}}",
  "userId": "{{userId2}}",
  "questionId": 1,
  "answer": "Paris",
  "timeTaken": 15000
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "correct": true,
  "points": 125
}
```

**Score Breakdown:**
- Base: 100 points
- Speed bonus: 25 points (answered in 15 seconds)
- **Total: 125 points**

---

### 1️⃣4️⃣ Submit Answer - Player 3 (Slow - 28 seconds)

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/quiz/answer`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (raw JSON):**
```json
{
  "roomCode": "{{roomCode}}",
  "userId": "{{userId3}}",
  "questionId": 1,
  "answer": "Paris",
  "timeTaken": 28000
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "correct": true,
  "points": 103
}
```

**Score Breakdown:**
- Base: 100 points
- Speed bonus: 3 points (answered in 28 seconds)
- **Total: 103 points**

---

### 1️⃣5️⃣ Submit Wrong Answer

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/quiz/answer`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (raw JSON):**
```json
{
  "roomCode": "{{roomCode}}",
  "userId": "{{userId1}}",
  "questionId": 2,
  "answer": "Wrong Answer",
  "timeTaken": 5000
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "correct": false,
  "points": 0
}
```

---

### 1️⃣6️⃣ Submit Answer After Timeout

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/quiz/answer`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (raw JSON):**
```json
{
  "roomCode": "{{roomCode}}",
  "userId": "{{userId1}}",
  "questionId": 1,
  "answer": "Paris",
  "timeTaken": 35000
}
```

**Expected Response (400 Bad Request):**
```json
{
  "success": false,
  "reason": "TIME_EXPIRED"
}
```

---

### 1️⃣7️⃣ Get Live Leaderboard

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/quiz/{{roomCode}}/leaderboard`  
**Headers:** None  
**Request Body:** None

**Expected Response (200 OK):**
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
    },
    {
      "userId": "770e8400-e29b-41d4-a716-446655440002",
      "score": 980,
      "correctAnswers": 8,
      "totalAnswers": 10,
      "accuracy": 80.0
    }
  ],
  "timestamp": 1701234567890
}
```

**Postman Test Script:**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Leaderboard has rankings", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.leaderboard).to.be.an('array');
    pm.expect(jsonData.leaderboard.length).to.be.greaterThan(0);
});

// Display top 3
var leaderboard = pm.response.json().leaderboard;
console.log("🏆 Top 3:");
leaderboard.slice(0, 3).forEach((player, index) => {
    console.log(`${index + 1}. User ${player.userId.substring(0, 8)}... - ${player.score} points`);
});
```

---

### 1️⃣8️⃣ Get WebSocket Metrics

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/websocket/metrics`  
**Headers:** None  
**Request Body:** None

**Expected Response (200 OK):**
```json
{
  "activeConnections": 3,
  "totalConnections": 5,
  "messagesSent": 145,
  "messagesReceived": 87,
  "errorCount": 0,
  "averageLatency": 45.3
}
```

---

### 1️⃣9️⃣ WebSocket Health Check

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/websocket/health`  
**Headers:** None  
**Request Body:** None

**Expected Response (200 OK):**
```json
{
  "status": "UP",
  "service": "WebSocket",
  "timestamp": "1701234567890"
}
```

---

## 📊 Summary of All Endpoints

| # | Method | Endpoint | Purpose |
|---|--------|----------|---------|
| 1 | POST | `/api/users/register` | Register new user |
| 2 | POST | `/api/users/login` | Login user |
| 3 | POST | `/api/rooms/create/{userId}` | Create game room |
| 4 | POST | `/api/rooms/join` | Join existing room |
| 5 | GET | `/api/rooms` | List all rooms |
| 6 | POST | `/api/game/{roomCode}/start` | Start game session |
| 7 | GET | `/api/game/{roomCode}/status` | Get session status |
| 8 | POST | `/api/quiz/{roomCode}/start` | **Start real-time quiz** ⭐ |
| 9 | POST | `/api/quiz/answer` | Submit answer |
| 10 | GET | `/api/quiz/{roomCode}/leaderboard` | Get leaderboard |
| 11 | GET | `/api/websocket/metrics` | Get WebSocket metrics |
| 12 | GET | `/api/websocket/health` | WebSocket health check |

---

## 🔄 Complete Test Flow

**Run in this order:**

1. Register 3 players → Save IDs
2. Create room (player 1) → Save roomCode
3. Player 2 joins room
4. Player 3 joins room
5. List rooms (verify 3 players)
6. Start game session (player 1)
7. Start real-time quiz
8. Submit 3 answers (different speeds)
9. Get live leaderboard
10. Repeat steps 8-9 for remaining questions
11. Check final leaderboard
12. View WebSocket metrics

---

## 💡 Pro Tips

**1. Save Environment Variables:**
After each registration/creation, save the IDs automatically using test scripts

**2. Test Speed Scoring:**
Submit answers with different `timeTaken` values:
- 5000 ms (5 sec) → ~148 points
- 15000 ms (15 sec) → ~125 points
- 25000 ms (25 sec) → ~105 points

**3. Test Error Cases:**
- Submit after 30 seconds → `TIME_EXPIRED`
- Wrong answer → 0 points
- Non-creator starting game → 403 Forbidden

**4. Use Collection Runner:**
Run entire sequence automatically with Postman Collection Runner

**5. Monitor WebSocket:**
Check `/api/websocket/metrics` to see live connections and message counts

---

## 🎯 Expected Timing

- **Total test duration:** ~6-8 minutes
- **Per question:** 30 seconds auto-advance
- **10 questions:** ~5 minutes
- **Setup/teardown:** ~1-3 minutes

🎮 **Happy Testing!**
