package com.coeus.backend_service.service;

import com.coeus.backend_service.model.GameSession;
import com.coeus.backend_service.model.PlayerStatus;
import com.coeus.backend_service.model.Question;
import com.coeus.backend_service.repository.QuestionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Real-Time Quiz Session Manager
 * Handles automatic question progression, timing, and live updates
 */
@Service
public class RealTimeQuizService {

    private final GameSessionService sessionService;
    private final QuestionRepository questionRepository;
    private final GameMessagingService messagingService;
    
    // Track active quiz sessions with their timers
    private final Map<String, QuizTimer> activeQuizzes = new ConcurrentHashMap<>();
    
    // Question duration in milliseconds (30 seconds)
    private static final long QUESTION_DURATION = 30000;
    
    // Scoring constants
    private static final int BASE_POINTS_CORRECT = 100;
    private static final int SPEED_BONUS_MAX = 50;
    
    public RealTimeQuizService(GameSessionService sessionService,
                               QuestionRepository questionRepository,
                               GameMessagingService messagingService) {
        this.sessionService = sessionService;
        this.questionRepository = questionRepository;
        this.messagingService = messagingService;
    }
    
    /**
     * Start a real-time quiz session with automatic question progression
     */
    public void startRealTimeQuiz(String roomCode) {
        Optional<GameSession> sessionOpt = sessionService.getSession(roomCode);
        
        if (sessionOpt.isPresent()) {
            GameSession session = sessionOpt.get();
            QuizTimer timer = new QuizTimer(roomCode, session.getQuestionIds().size());
            activeQuizzes.put(roomCode, timer);
            
            // Broadcast quiz started event
            Map<String, Object> startEvent = Map.of(
                "eventType", "QUIZ_STARTED",
                "roomCode", roomCode,
                "totalQuestions", session.getQuestionIds().size(),
                "questionDuration", QUESTION_DURATION
            );
            messagingService.sendGameStatus(roomCode, startEvent);
            
            // Start the first question
            sendCurrentQuestion(roomCode);
        }
    }
    
    /**
     * Send current question to all participants
     */
    private void sendCurrentQuestion(String roomCode) {
        Optional<GameSession> sessionOpt = sessionService.getSession(roomCode);
        
        if (sessionOpt.isEmpty()) return;
        
        GameSession session = sessionOpt.get();
        Long questionId = session.getCurrentQuestionId();
        
        if (questionId == null) {
            endQuiz(roomCode);
            return;
        }
        
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        
        if (questionOpt.isPresent()) {
            Question question = questionOpt.get();
            
            Map<String, Object> questionData = Map.of(
                "eventType", "NEW_QUESTION",
                "questionNumber", session.getCurrentQuestionIndex() + 1,
                "totalQuestions", session.getQuestionIds().size(),
                "questionId", question.getId(),
                "questionText", question.getQuestionText(),
                "options", List.of(
                    question.getOptionA(),
                    question.getOptionB(),
                    question.getOptionC(),
                    question.getOptionD()
                ),
                "category", question.getCategory(),
                "difficulty", question.getDifficultyLevel(),
                "startTime", System.currentTimeMillis(),
                "duration", QUESTION_DURATION
            );
            
            messagingService.sendGameStatus(roomCode, questionData);
            System.out.println("Sent question " + (session.getCurrentQuestionIndex() + 1) + " to room " + roomCode);
        }
    }
    
    /**
     * Check active quizzes every second
     */
    @Scheduled(fixedRate = 1000)
    public void checkQuizTimers() {
        long currentTime = System.currentTimeMillis();
        
        activeQuizzes.forEach((roomCode, timer) -> {
            if (currentTime - timer.questionStartTime >= QUESTION_DURATION) {
                // Time's up for current question
                handleQuestionTimeout(roomCode);
            } else {
                // Send countdown updates every 5 seconds
                long timeRemaining = QUESTION_DURATION - (currentTime - timer.questionStartTime);
                if (timeRemaining % 5000 < 1000) { // Every 5 seconds
                    sendTimeUpdate(roomCode, timeRemaining);
                }
            }
        });
    }
    
    /**
     * Handle question timeout - move to next question
     */
    private void handleQuestionTimeout(String roomCode) {
        QuizTimer timer = activeQuizzes.get(roomCode);
        if (timer == null) return;
        
        // Broadcast time's up
        Map<String, Object> timeoutEvent = Map.of(
            "eventType", "QUESTION_TIMEOUT",
            "roomCode", roomCode
        );
        messagingService.sendGameStatus(roomCode, timeoutEvent);
        
        // Wait 3 seconds to show results, then move to next
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Move to next question
        Optional<GameSession> sessionOpt = sessionService.nextQuestion(roomCode);
        
        if (sessionOpt.isPresent()) {
            GameSession session = sessionOpt.get();
            
            if (session.getStatus() == GameSession.GameStatus.FINISHED) {
                endQuiz(roomCode);
            } else {
                // Update timer and send next question
                timer.questionStartTime = System.currentTimeMillis();
                timer.currentQuestion++;
                sendCurrentQuestion(roomCode);
            }
        }
    }
    
    /**
     * Send time remaining update
     */
    private void sendTimeUpdate(String roomCode, long timeRemaining) {
        Map<String, Object> timeUpdate = Map.of(
            "eventType", "TIME_UPDATE",
            "timeRemaining", timeRemaining
        );
        messagingService.sendGameStatus(roomCode, timeUpdate);
    }
    
    /**
     * Process answer submission with speed-based scoring
     */
    public Map<String, Object> processAnswer(String roomCode, String userId, 
                                             Long questionId, String answer, long timeTaken) {
        
        // Validate submission is within time limit
        if (timeTaken > QUESTION_DURATION) {
            return Map.of("success", false, "reason", "TIME_EXPIRED");
        }
        
        // Get question to check correctness
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        if (questionOpt.isEmpty()) {
            return Map.of("success", false, "reason", "QUESTION_NOT_FOUND");
        }
        
        Question question = questionOpt.get();
        boolean isCorrect = question.getCorrectAnswer().equalsIgnoreCase(answer);
        
        // Calculate score with speed bonus
        int points = 0;
        if (isCorrect) {
            points = BASE_POINTS_CORRECT;
            
            // Speed bonus: faster answers get more points
            double speedFactor = 1.0 - (timeTaken / (double) QUESTION_DURATION);
            int speedBonus = (int) (SPEED_BONUS_MAX * speedFactor);
            points += speedBonus;
        }
        
        // Submit to game session
        boolean success = sessionService.submitAnswer(roomCode, userId, questionId, answer, timeTaken);
        
        if (success) {
            // Send personal feedback
            Map<String, Object> feedback = Map.of(
                "eventType", "ANSWER_RESULT",
                "questionId", questionId,
                "correct", isCorrect,
                "points", points,
                "timeTaken", timeTaken,
                "correctAnswer", question.getCorrectAnswer()
            );
            messagingService.sendUserFeedback(userId, feedback);
            
            // Broadcast answer statistics (without revealing who answered)
            sendAnswerStatistics(roomCode, questionId);
            
            return Map.of(
                "success", true,
                "correct", isCorrect,
                "points", points
            );
        }
        
        return Map.of("success", false, "reason", "SUBMISSION_FAILED");
    }
    
    /**
     * Send live answer statistics
     */
    private void sendAnswerStatistics(String roomCode, Long questionId) {
        Optional<GameSession> sessionOpt = sessionService.getSession(roomCode);
        
        if (sessionOpt.isPresent()) {
            GameSession session = sessionOpt.get();
            
            int totalPlayers = session.getPlayerStatuses().size();
            long answeredCount = session.getPlayerStatuses().values().stream()
                .filter(ps -> ps.getAnswers().stream()
                    .anyMatch(a -> a.getQuestionId().equals(questionId)))
                .count();
            
            Map<String, Object> stats = Map.of(
                "eventType", "ANSWER_STATS",
                "questionId", questionId,
                "answered", answeredCount,
                "total", totalPlayers,
                "percentage", (answeredCount * 100.0) / totalPlayers
            );
            
            messagingService.sendGameStatus(roomCode, stats);
        }
    }
    
    /**
     * End quiz and show final leaderboard
     */
    private void endQuiz(String roomCode) {
        activeQuizzes.remove(roomCode);
        
        Optional<GameSession> sessionOpt = sessionService.getSession(roomCode);
        
        if (sessionOpt.isPresent()) {
            GameSession session = sessionOpt.get();
            
            // Generate leaderboard
            List<Map<String, Object>> leaderboard = generateLeaderboard(session);
            
            Map<String, Object> finalEvent = Map.of(
                "eventType", "QUIZ_FINISHED",
                "roomCode", roomCode,
                "leaderboard", leaderboard
            );
            
            messagingService.sendGameStatus(roomCode, finalEvent);
            System.out.println("Quiz " + roomCode + " finished. Leaderboard sent.");
        }
    }
    
    /**
     * Generate leaderboard sorted by score (then accuracy, then speed)
     */
    public List<Map<String, Object>> generateLeaderboard(GameSession session) {
        return session.getPlayerStatuses().entrySet().stream()
            .map(entry -> {
                String userId = entry.getKey();
                PlayerStatus status = entry.getValue();
                
                return Map.<String, Object>of(
                    "userId", userId,
                    "score", status.getScore(),
                    "correctAnswers", status.getCorrectAnswers(),
                    "totalAnswers", status.getQuestionsAnswered(),
                    "accuracy", status.getQuestionsAnswered() > 0 
                        ? (status.getCorrectAnswers() * 100.0 / status.getQuestionsAnswered()) 
                        : 0.0
                );
            })
            .sorted((a, b) -> {
                // Sort by score (descending)
                int scoreCompare = Integer.compare((Integer) b.get("score"), (Integer) a.get("score"));
                if (scoreCompare != 0) return scoreCompare;
                
                // If scores are equal, sort by accuracy
                int accuracyCompare = Double.compare((Double) b.get("accuracy"), (Double) a.get("accuracy"));
                if (accuracyCompare != 0) return accuracyCompare;
                
                // If still equal, sort by total correct answers
                return Integer.compare((Integer) b.get("correctAnswers"), (Integer) a.get("correctAnswers"));
            })
            .collect(Collectors.toList());
    }
    
    /**
     * Get live leaderboard during the game
     */
    public List<Map<String, Object>> getLiveLeaderboard(String roomCode) {
        Optional<GameSession> sessionOpt = sessionService.getSession(roomCode);
        return sessionOpt.map(this::generateLeaderboard).orElse(new ArrayList<>());
    }
    
    /**
     * Inner class to track quiz timing
     */
    private static class QuizTimer {
        @SuppressWarnings("unused")
        String roomCode;
        long questionStartTime;
        @SuppressWarnings("unused")
        int currentQuestion;
        @SuppressWarnings("unused")
        int totalQuestions;
        
        QuizTimer(String roomCode, int totalQuestions) {
            this.roomCode = roomCode;
            this.questionStartTime = System.currentTimeMillis();
            this.currentQuestion = 0;
            this.totalQuestions = totalQuestions;
        }
    }
}
