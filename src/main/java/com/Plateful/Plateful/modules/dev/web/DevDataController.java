package com.Plateful.Plateful.modules.dev.web;

import com.Plateful.Plateful.modules.dev.dto.DevSeedResponse;
import com.Plateful.Plateful.modules.dev.service.DevDataSeederService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Dev Mode Data Seeder Controller
 * Manages demo data: seed, clear, reset
 * 
 * DEV-ONLY: This controller is completely disabled in production via @Profile("dev")
 */
@RestController
@RequestMapping("/dev/data")
@Profile("dev")
@RequiredArgsConstructor
public class DevDataController {

    private static final Logger logger = LoggerFactory.getLogger(DevDataController.class);

    private final DevDataSeederService devDataSeederService;

    /**
     * Seed full demo data: restaurant, branches, tables, menu items, users
     * 
     * POST /dev/data/seed
     * 
     * @return Seeded data details and credentials
     */
    @PostMapping("/seed")
    public ResponseEntity<DevSeedResponse> seedDemoData() {
        logger.info("Dev Mode: Seeding demo data...");
        
        DevSeedResponse response = devDataSeederService.seedDemoData();
        
        return ResponseEntity.ok(response);
    }

    /**
     * Clear all demo data
     * 
     * DELETE /dev/data/clear
     * 
     * @return Success message
     */
    @DeleteMapping("/clear")
    public ResponseEntity<String> clearDemoData() {
        logger.info("Dev Mode: Clearing demo data...");
        
        String message = devDataSeederService.clearDemoData();
        
        return ResponseEntity.ok(message);
    }

    /**
     * Reset to default demo state (clear + seed)
     * 
     * POST /dev/data/reset
     * 
     * @return Seeded data details and credentials
     */
    @PostMapping("/reset")
    public ResponseEntity<DevSeedResponse> resetDemoData() {
        logger.info("Dev Mode: Resetting demo data...");
        
        DevSeedResponse response = devDataSeederService.resetDemoData();
        
        return ResponseEntity.ok(response);
    }
}

