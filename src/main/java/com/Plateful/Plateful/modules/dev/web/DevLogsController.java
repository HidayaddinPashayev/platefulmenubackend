package com.Plateful.Plateful.modules.dev.web;

import com.Plateful.Plateful.modules.dev.dto.DevLogEntry;
import com.Plateful.Plateful.modules.dev.service.DevLoggingService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Dev Mode Logging Controller
 * Provides access to development logs: requests, Firebase, errors, auth
 * 
 * DEV-ONLY: This controller is completely disabled in production via @Profile("dev")
 */
@RestController
@RequestMapping("/dev/logs")
@Profile("dev")
@RequiredArgsConstructor
public class DevLogsController {

    private static final Logger logger = LoggerFactory.getLogger(DevLogsController.class);

    private final DevLoggingService devLoggingService;

    /**
     * Get request logs
     * 
     * GET /dev/logs/requests?limit=50
     * 
     * @param limit Optional limit (default: 100, max: 1000)
     * @return List of request log entries
     */
    @GetMapping("/requests")
    public ResponseEntity<List<DevLogEntry>> getRequestLogs(@RequestParam(required = false) Integer limit) {
        logger.info("Dev Mode: Fetching request logs (limit={})", limit);
        
        List<DevLogEntry> logs = devLoggingService.getRequestLogs(limit);
        
        return ResponseEntity.ok(logs);
    }

    /**
     * Get Firebase operation logs
     * 
     * GET /dev/logs/firebase?limit=50
     * 
     * @param limit Optional limit (default: 100, max: 1000)
     * @return List of Firebase log entries
     */
    @GetMapping("/firebase")
    public ResponseEntity<List<DevLogEntry>> getFirebaseLogs(@RequestParam(required = false) Integer limit) {
        logger.info("Dev Mode: Fetching Firebase logs (limit={})", limit);
        
        List<DevLogEntry> logs = devLoggingService.getFirebaseLogs(limit);
        
        return ResponseEntity.ok(logs);
    }

    /**
     * Get error logs
     * 
     * GET /dev/logs/errors?limit=50
     * 
     * @param limit Optional limit (default: 100, max: 1000)
     * @return List of error log entries
     */
    @GetMapping("/errors")
    public ResponseEntity<List<DevLogEntry>> getErrorLogs(@RequestParam(required = false) Integer limit) {
        logger.info("Dev Mode: Fetching error logs (limit={})", limit);
        
        List<DevLogEntry> logs = devLoggingService.getErrorLogs(limit);
        
        return ResponseEntity.ok(logs);
    }

    /**
     * Get authentication logs
     * 
     * GET /dev/logs/auth?limit=50
     * 
     * @param limit Optional limit (default: 100, max: 1000)
     * @return List of authentication log entries
     */
    @GetMapping("/auth")
    public ResponseEntity<List<DevLogEntry>> getAuthLogs(@RequestParam(required = false) Integer limit) {
        logger.info("Dev Mode: Fetching auth logs (limit={})", limit);
        
        List<DevLogEntry> logs = devLoggingService.getAuthLogs(limit);
        
        return ResponseEntity.ok(logs);
    }

    /**
     * Clear all logs
     * 
     * DELETE /dev/logs
     * 
     * @return Success message
     */
    @DeleteMapping
    public ResponseEntity<String> clearLogs() {
        logger.info("Dev Mode: Clearing all logs...");
        
        devLoggingService.clearLogs();
        
        return ResponseEntity.ok("Dev Mode: All logs cleared successfully");
    }
}

