package com.Plateful.Plateful.modules.dev.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Response DTO for Dev Mode data seeding
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DevSeedResponse {
    private String message;
    private Map<String, Object> createdData;
    private Map<String, String> credentials; // username -> password for easy testing
}

