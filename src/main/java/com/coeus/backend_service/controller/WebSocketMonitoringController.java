package com.coeus.backend_service.controller;

import com.coeus.backend_service.service.WebSocketMetricsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * J. WebSocket Monitoring Endpoint
 * REST endpoint to monitor WebSocket health and metrics.
 */
@RestController
@RequestMapping("/api/websocket")
public class WebSocketMonitoringController {

    private final WebSocketMetricsService metricsService;

    public WebSocketMonitoringController(WebSocketMetricsService metricsService) {
        this.metricsService = metricsService;
    }

    /**
     * Get current WebSocket metrics.
     * GET http://localhost:8080/api/websocket/metrics
     */
    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getMetrics() {
        return ResponseEntity.ok(metricsService.getMetrics());
    }

    /**
     * Health check endpoint for WebSocket service.
     * GET http://localhost:8080/api/websocket/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "WebSocket",
            "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }
}
