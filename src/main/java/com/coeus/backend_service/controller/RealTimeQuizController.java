package com.coeus.backend_service.controller;

import com.coeus.backend_service.service.RealTimeQuizService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for Real-Time Quiz Sessions
 * Handles quiz lifecycle and live interactions
 */
@RestController
@RequestMapping("/api/quiz")
public class RealTimeQuizController {

    private final RealTimeQuizService quizService;

    public RealTimeQuizController(RealTimeQuizService quizService) {
        this.quizService = quizService;
    }

    /**
     * Start a real-time quiz session
     * POST http://localhost:8080/api/quiz/{roomCode}/start
     */
    @PostMapping("/{roomCode}/start")
    public ResponseEntity<Map<String, String>> startQuiz(@PathVariable String roomCode) {
        try {
            quizService.startRealTimeQuiz(roomCode);
            return ResponseEntity.ok(Map.of(
                "status", "started",
                "roomCode", roomCode,
                "message", "Real-time quiz started successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Submit an answer during live quiz
     * POST http://localhost:8080/api/quiz/answer
     * 
     * Body: {
     *   "roomCode": "ABC123",
     *   "userId": "user-id",
     *   "questionId": 1,
     *   "answer": "Option A",
     *   "timeTaken": 5432
     * }
     */
    @PostMapping("/answer")
    public ResponseEntity<Map<String, Object>> submitAnswer(@RequestBody QuizAnswerRequest request) {
        Map<String, Object> result = quizService.processAnswer(
            request.getRoomCode(),
            request.getUserId(),
            request.getQuestionId(),
            request.getAnswer(),
            request.getTimeTaken()
        );
        
        boolean success = (Boolean) result.getOrDefault("success", false);
        
        if (success) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
    }

    /**
     * Get live leaderboard during quiz
     * GET http://localhost:8080/api/quiz/{roomCode}/leaderboard
     */
    @GetMapping("/{roomCode}/leaderboard")
    public ResponseEntity<Map<String, Object>> getLiveLeaderboard(@PathVariable String roomCode) {
        List<Map<String, Object>> leaderboard = quizService.getLiveLeaderboard(roomCode);
        
        return ResponseEntity.ok(Map.of(
            "roomCode", roomCode,
            "leaderboard", leaderboard,
            "timestamp", System.currentTimeMillis()
        ));
    }

    /**
     * DTO for quiz answer submission
     */
    public static class QuizAnswerRequest {
        private String roomCode;
        private String userId;
        private Long questionId;
        private String answer;
        private long timeTaken; // milliseconds

        // Getters and Setters
        public String getRoomCode() { return roomCode; }
        public void setRoomCode(String roomCode) { this.roomCode = roomCode; }

        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }

        public Long getQuestionId() { return questionId; }
        public void setQuestionId(Long questionId) { this.questionId = questionId; }

        public String getAnswer() { return answer; }
        public void setAnswer(String answer) { this.answer = answer; }

        public long getTimeTaken() { return timeTaken; }
        public void setTimeTaken(long timeTaken) { this.timeTaken = timeTaken; }
    }
}
