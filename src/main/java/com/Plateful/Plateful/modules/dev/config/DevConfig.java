package com.Plateful.Plateful.modules.dev.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Development Mode Configuration
 * 
 * All Dev Mode features are enabled ONLY when spring.profiles.active=dev
 * This configuration is completely disabled in production.
 */
@Configuration
@Profile("dev")
public class DevConfig {
    
    // Dev Mode is enabled via @Profile("dev") annotation
    // All dev services and controllers must be annotated with @Profile("dev")
    // This ensures Dev Mode is completely disabled in production
    
}

