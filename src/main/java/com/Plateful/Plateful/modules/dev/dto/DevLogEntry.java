package com.Plateful.Plateful.modules.dev.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Log entry DTO for Dev Mode logging
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DevLogEntry {
    private Instant timestamp;
    private String level;
    private String category;
    private String message;
    private Object data;
}
