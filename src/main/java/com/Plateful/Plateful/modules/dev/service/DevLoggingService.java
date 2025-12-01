package com.Plateful.Plateful.modules.dev.service;

import com.Plateful.Plateful.modules.dev.dto.DevLogEntry;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

/**
 * Dev Mode Logging Service
 * Captures and provides logs for debugging during development
 * 
 * DEV-ONLY: This service is completely disabled in production
 * via @Profile("dev")
 */
@Service
@Profile("dev")
@RequiredArgsConstructor
public class DevLoggingService {

    private static final Logger logger = LoggerFactory.getLogger(DevLoggingService.class);

    // In-memory log storage (use ConcurrentLinkedQueue for thread safety)
    private final ConcurrentLinkedQueue<DevLogEntry> requestLogs = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<DevLogEntry> firebaseLogs = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<DevLogEntry> errorLogs = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<DevLogEntry> authLogs = new ConcurrentLinkedQueue<>();

    // Maximum logs to keep in memory
    private static final int MAX_LOGS = 1000;

    /**
     * Get request logs
     */
    public List<DevLogEntry> getRequestLogs(Integer limit) {
        int maxResults = limit != null && limit > 0 ? Math.min(limit, MAX_LOGS) : 100;
        return requestLogs.stream()
                .limit(maxResults)
                .collect(Collectors.toList());
    }

    /**
     * Get Firebase operation logs
     */
    public List<DevLogEntry> getFirebaseLogs(Integer limit) {
        int maxResults = limit != null && limit > 0 ? Math.min(limit, MAX_LOGS) : 100;
        return firebaseLogs.stream()
                .limit(maxResults)
                .collect(Collectors.toList());
    }

    /**
     * Get error logs
     */
    public List<DevLogEntry> getErrorLogs(Integer limit) {
        int maxResults = limit != null && limit > 0 ? Math.min(limit, MAX_LOGS) : 100;
        return errorLogs.stream()
                .limit(maxResults)
                .collect(Collectors.toList());
    }

    /**
     * Get authentication logs
     */
    public List<DevLogEntry> getAuthLogs(Integer limit) {
        int maxResults = limit != null && limit > 0 ? Math.min(limit, MAX_LOGS) : 100;
        return authLogs.stream()
                .limit(maxResults)
                .collect(Collectors.toList());
    }

    /**
     * Log a request
     */
    public void logRequest(String method, String path, Object requestBody, Object responseBody, Long durationMs) {
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("method", method);
        data.put("path", path);
        data.put("requestBody", requestBody != null ? requestBody.toString() : "null");
        data.put("responseBody", responseBody != null ? responseBody.toString() : "null");
        data.put("durationMs", durationMs != null ? durationMs : 0);

        DevLogEntry entry = new DevLogEntry(
                Instant.now(),
                "INFO",
                "REQUEST",
                String.format("%s %s (Duration: %dms)", method, path, durationMs),
                data);
        addLog(requestLogs, entry);
    }

    /**
     * Log a Firebase operation
     */
    public void logFirebaseOperation(String operation, String path, Object data) {
        java.util.Map<String, Object> logData = new java.util.HashMap<>();
        logData.put("operation", operation);
        logData.put("path", path);
        logData.put("data", data != null ? data.toString() : "null");

        DevLogEntry entry = new DevLogEntry(
                Instant.now(),
                "INFO",
                "FIREBASE",
                String.format("Firebase %s: %s", operation, path),
                logData);
        addLog(firebaseLogs, entry);
        logger.debug("Dev Mode: Firebase {} at {}", operation, path);
    }

    /**
     * Log an error
     */
    public void logError(String message, Throwable error) {
        java.util.Map<String, Object> logData = new java.util.HashMap<>();
        logData.put("error", error != null ? error.getMessage() : "Unknown error");
        logData.put("stackTrace", error != null ? getStackTrace(error) : "N/A");

        DevLogEntry entry = new DevLogEntry(
                Instant.now(),
                "ERROR",
                "ERROR",
                message,
                logData);
        addLog(errorLogs, entry);
        logger.error("Dev Mode: Error logged - {}", message, error);
    }

    /**
     * Log an authentication event
     */
    public void logAuth(String event, String username, String role, Object details) {
        java.util.Map<String, Object> logData = new java.util.HashMap<>();
        logData.put("event", event);
        logData.put("username", username != null ? username : "N/A");
        logData.put("role", role != null ? role : "N/A");
        logData.put("details", details != null ? details.toString() : "null");

        DevLogEntry entry = new DevLogEntry(
                Instant.now(),
                "INFO",
                "AUTH",
                String.format("Auth %s: %s (%s)", event, username, role),
                logData);
        addLog(authLogs, entry);
        logger.info("Dev Mode: Auth event - {} for user {} with role {}", event, username, role);
    }

    /**
     * Clear all logs
     */
    public void clearLogs() {
        requestLogs.clear();
        firebaseLogs.clear();
        errorLogs.clear();
        authLogs.clear();
        logger.info("Dev Mode: All logs cleared");
    }

    /**
     * Add log entry and maintain max size
     */
    private void addLog(ConcurrentLinkedQueue<DevLogEntry> logQueue, DevLogEntry entry) {
        logQueue.offer(entry);
        // Maintain max size
        while (logQueue.size() > MAX_LOGS) {
            logQueue.poll();
        }
    }

    /**
     * Get stack trace as string
     */
    private String getStackTrace(Throwable error) {
        if (error == null)
            return "N/A";
        StringBuilder sb = new StringBuilder();
        for (StackTraceElement element : error.getStackTrace()) {
            sb.append(element.toString()).append("\n");
        }
        return sb.toString();
    }
}
