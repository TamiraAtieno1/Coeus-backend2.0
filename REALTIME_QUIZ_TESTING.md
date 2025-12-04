# Real-Time Quiz Session - Testing Guide

## 🎮 Overview

The real-time quiz system allows multiple players to participate in synchronized quiz sessions with:
- **Timed Questions**: 30 seconds per question
- **Simultaneous Display**: All players see questions at the same time
- **Speed-Based Scoring**: Faster correct answers earn more points
- **Live Leaderboard**: Real-time ranking updates
- **Automatic Progression**: Questions advance automatically

---

## 📋 Complete Testing Flow

### **Step 1: Register Users**

```http
POST http://localhost:8080/api/users/register
Content-Type: application/json

{
  "username": "player1",
  "password": "pass123"
}
```

Repeat for multiple players (player2, player3, etc.)

**Save the `id` from each response**

---

### **Step 2: Create Game Room**

```http
POST http://localhost:8080/api/rooms/create/{creatorUserId}
```

Example:
```http
POST http://localhost:8080/api/rooms/create/user-uuid-here
```

**Response:**
```json
{
  "roomCode": "ABC123",
  "creatorUserId": "user-uuid-here",
  "players": ["user-uuid-here"],
  "maxPlayers": 4,
  "gameStarted": false,
  "creationTimestamp": 1701234567890
}
```

**Save the `roomCode`**

---

### **Step 3: Other Players Join Room**

```http
POST http://localhost:8080/api/rooms/join
Content-Type: application/json

{
  "roomCode": "ABC123",
  "userId": "player2-uuid"
}
```

Repeat for each player joining.

---

### **Step 4: Start Game Session**

First, create the game session (existing endpoint):

```http
POST http://localhost:8080/api/game/ABC123/start?creatorUserId=user-uuid-here
```

**Request Parameters:**
- URL Path: `roomCode` (e.g., ABC123)
- Query Param: `creatorUserId` (the creator's user ID)

**No Request Body Required**

**Expected Response (200 OK):**
```json
{
  "roomCode": "ABC123",
  "questionIds": [1, 5, 3, 8, 2, 9, 4, 7, 6, 10],
  "currentQuestionIndex": 0,
  "questionStartTime": 1701234567890,
  "status": "RUNNING",
  "playerStatuses": {
    "player1-uuid": {
      "score": 0,
      "correctAnswers": 0,
      "questionsAnswered": 0,
      "answers": []
    },
    "player2-uuid": {
      "score": 0,
      "correctAnswers": 0,
      "questionsAnswered": 0,
      "answers": []
    }
  }
}
```

**Error Response (403 Forbidden):**
```json
"Only the creator can start the game or room not found"
```

This initializes the session with questions.

---

### **Step 5: Start Real-Time Quiz** ⭐

```http
POST http://localhost:8080/api/quiz/ABC123/start
```

**What Happens:**
1. All connected players receive `QUIZ_STARTED` event via WebSocket
2. First question automatically broadcasts to all players
3. 30-second timer starts
4. Players see: question text, 4 options, countdown timer

**WebSocket Event (Broadcast):**
```json
{
  "eventType": "NEW_QUESTION",
  "questionNumber": 1,
  "totalQuestions": 10,
  "questionId": 1,
  "questionText": "What is the capital of France?",
  "options": ["London", "Paris", "Berlin", "Madrid"],
  "category": "Geography",
  "difficulty": 1,
  "startTime": 1701234567890,
  "duration": 30000
}
```

---

### **Step 6: Submit Answers** ⏱️

Players submit answers while timer is running:

```http
POST http://localhost:8080/api/quiz/answer
Content-Type: application/json

{
  "roomCode": "ABC123",
  "userId": "player1-uuid",
  "questionId": 1,
  "answer": "Paris",
  "timeTaken": 5432
}
```

**Scoring Formula:**
- Base Points (Correct): **100**
- Speed Bonus: **0-50 points**
  - Answered in 5 sec → +45 points
  - Answered in 15 sec → +25 points
  - Answered in 25 sec → +5 points

**Response:**
```json
{
  "success": true,
  "correct": true,
  "points": 145
}
```

**Personal Feedback (WebSocket to user):**
```json
{
  "eventType": "ANSWER_RESULT",
  "questionId": 1,
  "correct": true,
  "points": 145,
  "timeTaken": 5432,
  "correctAnswer": "Paris"
}
```

---

### **Step 7: Live Updates During Quiz** 📊

#### **Answer Statistics** (Broadcast to all):
```json
{
  "eventType": "ANSWER_STATS",
  "questionId": 1,
  "answered": 3,
  "total": 4,
  "percentage": 75.0
}
```

#### **Time Updates** (Every 5 seconds):
```json
{
  "eventType": "TIME_UPDATE",
  "timeRemaining": 15000
}
```

#### **Question Timeout**:
```json
{
  "eventType": "QUESTION_TIMEOUT",
  "roomCode": "ABC123"
}
```

---

### **Step 8: Get Live Leaderboard**

```http
GET http://localhost:8080/api/quiz/ABC123/leaderboard
```

**Response:**
```json
{
  "roomCode": "ABC123",
  "leaderboard": [
    {
      "userId": "player1-uuid",
      "score": 1245,
      "correctAnswers": 9,
      "totalAnswers": 10,
      "accuracy": 90.0
    },
    {
      "userId": "player2-uuid",
      "score": 1180,
      "correctAnswers": 9,
      "totalAnswers": 10,
      "accuracy": 90.0
    },
    {
      "userId": "player3-uuid",
      "score": 980,
      "correctAnswers": 8,
      "totalAnswers": 10,
      "accuracy": 80.0
    }
  ],
  "timestamp": 1701234567890
}
```

---

### **Step 9: Quiz Completion** 🏆

After all 10 questions, final leaderboard broadcasts:

**WebSocket Event:**
```json
{
  "eventType": "QUIZ_FINISHED",
  "roomCode": "ABC123",
  "leaderboard": [
    {
      "userId": "player1-uuid",
      "score": 1245,
      "correctAnswers": 9,
      "totalAnswers": 10,
      "accuracy": 90.0
    }
  ]
}
```

---

## 🔌 WebSocket Integration

### **Connection Setup**

```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('Connected: ' + frame);
    
    // Subscribe to game status
    stompClient.subscribe('/topic/game/ABC123/status', function(message) {
        const event = JSON.parse(message.body);
        handleGameEvent(event);
    });
    
    // Subscribe to personal feedback
    stompClient.subscribe('/user/player1-uuid/queue/feedback', function(message) {
        const feedback = JSON.parse(message.body);
        handlePersonalFeedback(feedback);
    });
});
```

### **Event Handlers**

```javascript
function handleGameEvent(event) {
    switch(event.eventType) {
        case 'QUIZ_STARTED':
            console.log('Quiz started!');
            break;
        case 'NEW_QUESTION':
            displayQuestion(event);
            startTimer(event.duration);
            break;
        case 'TIME_UPDATE':
            updateTimer(event.timeRemaining);
            break;
        case 'QUESTION_TIMEOUT':
            disableAnswerButtons();
            break;
        case 'ANSWER_STATS':
            updateStats(event);
            break;
        case 'QUIZ_FINISHED':
            showFinalLeaderboard(event.leaderboard);
            break;
    }
}

function handlePersonalFeedback(feedback) {
    if (feedback.eventType === 'ANSWER_RESULT') {
        showAnswerFeedback(feedback.correct, feedback.points);
    }
}
```

---

## 🧪 Testing Scenarios

### **Scenario 1: Single Player**
1. Register 1 user
2. Create room
3. Start quiz
4. Answer all questions
5. Verify leaderboard shows 1 player

### **Scenario 2: Multiple Players - Speed Matters**
1. Register 3 players
2. All join same room
3. Start quiz
4. Player 1 answers fast (5 sec) → More points
5. Player 2 answers slow (25 sec) → Fewer points
6. Player 3 doesn't answer → 0 points
7. Verify leaderboard ranks by score

### **Scenario 3: Late Submission**
1. Start quiz
2. Wait for question timeout (30 sec)
3. Try to submit answer after timeout
4. Should receive error: `TIME_EXPIRED`

### **Scenario 4: Accuracy Tiebreaker**
1. Two players get same total score
2. System ranks by accuracy (correct/total)
3. If still tied, ranks by total correct answers

---

## 📊 Key Features

✅ **Automatic Question Progression** - No manual intervention needed
✅ **Synchronized Timing** - All players see same question simultaneously
✅ **Speed-Based Scoring** - Rewards quick thinking
✅ **Live Statistics** - See how many players have answered
✅ **Personal Feedback** - Each player gets their own results
✅ **Smart Leaderboard** - Sorted by score → accuracy → correct answers
✅ **Timeout Handling** - Auto-advance after 30 seconds
✅ **Concurrent Sessions** - Multiple rooms can run simultaneously

---

## 🎯 Postman Collection Sequence

1. **Register 3 users** → Save IDs
2. **Create room** → Save roomCode
3. **Join room** (2 more players)
4. **Start game session**
5. **Start real-time quiz**
6. **Submit answers** (all 3 players with different speeds)
7. **Get live leaderboard**
8. Wait for 10 questions to complete
9. **View final rankings**

---

## 🐛 Common Issues & Solutions

**Issue**: "TIME_EXPIRED" error
- **Solution**: Submit answer within 30 seconds

**Issue**: No WebSocket events
- **Solution**: Ensure WebSocket connection is established before starting quiz

**Issue**: Questions not advancing
- **Solution**: Make sure `@EnableScheduling` is active in main application

**Issue**: Score calculation wrong
- **Solution**: Verify `timeTaken` is in milliseconds

---

## 🚀 Next Steps

- Add authentication to WebSocket connections
- Implement pause/resume functionality
- Add question difficulty multipliers
- Create rematch feature
- Add chat system for players
- Implement power-ups or lifelines

Your real-time quiz system is now fully functional! 🎉
