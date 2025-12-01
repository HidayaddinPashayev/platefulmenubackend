package com.Plateful.Plateful.modules.kitchen.application;

import com.Plateful.Plateful.dto.KdsAuthStatusDTO;
import com.Plateful.Plateful.dto.KdsLoginResponseDTO;
import com.Plateful.Plateful.dto.KitchenPinInfoDTO;
import com.Plateful.Plateful.entity.KitchenPin;
import com.Plateful.Plateful.entity.KitchenSession;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.KitchenPinRequiredException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.exception.UnauthorizedException;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.modules.kitchen.domain.port.KitchenPinRepositoryPort;
import com.Plateful.Plateful.modules.kitchen.domain.port.KitchenSessionRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of KitchenAccessService.
 * Handles PIN hashing, verification, session creation, and token validation.
 */
@Service
public class KitchenAccessServiceImpl implements KitchenAccessService {

    private static final Logger logger = LoggerFactory.getLogger(KitchenAccessServiceImpl.class);
    private static final int PIN_LENGTH = 6;
    private static final int SESSION_DURATION_HOURS = 12;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final KitchenPinRepositoryPort kitchenPinRepository;
    private final KitchenSessionRepositoryPort kitchenSessionRepository;
    private final BranchRepositoryPort branchRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public KitchenAccessServiceImpl(
            KitchenPinRepositoryPort kitchenPinRepository,
            KitchenSessionRepositoryPort kitchenSessionRepository,
            BranchRepositoryPort branchRepository,
            PasswordEncoder passwordEncoder) {
        this.kitchenPinRepository = kitchenPinRepository;
        this.kitchenSessionRepository = kitchenSessionRepository;
        this.branchRepository = branchRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public KitchenPinInfoDTO getPinInfoForBranch(Long branchId) {
        validateBranchExists(branchId);
        Optional<KitchenPin> pinOpt = kitchenPinRepository.findByBranchId(branchId);

        KitchenPinInfoDTO dto = new KitchenPinInfoDTO();
        dto.setBranchId(branchId);

        if (pinOpt.isPresent()) {
            KitchenPin pin = pinOpt.get();
            dto.setIsSet(true);
            dto.setCreatedAt(pin.getCreatedAt());
            dto.setLastUpdatedAt(pin.getUpdatedAt());
            dto.setMaskedPin(maskPin(pin.getHashedPin())); // Mask based on hash (last 2 digits visible)
        } else {
            dto.setIsSet(false);
            dto.setCreatedAt(null);
            dto.setLastUpdatedAt(null);
            dto.setMaskedPin(null);
        }

        return dto;
    }

    @Override
    public KitchenPinInfoDTO setPinForBranch(Long branchId, String rawPin) {
        logger.info("Setting PIN for branchId: {}", branchId);
        validateBranchExists(branchId);
        validatePinFormat(rawPin);

        String hashedPin = passwordEncoder.encode(rawPin);
        Instant now = Instant.now();

        Optional<KitchenPin> existingOpt = kitchenPinRepository.findByBranchId(branchId);
        KitchenPin pin;
        if (existingOpt.isPresent()) {
            pin = existingOpt.get();
            logger.debug("Updating existing PIN for branchId: {}", branchId);
            pin.setHashedPin(hashedPin);
            pin.setUpdatedAt(now);
        } else {
            logger.debug("Creating new PIN for branchId: {}", branchId);
            pin = new KitchenPin();
            pin.setBranchId(branchId);
            pin.setHashedPin(hashedPin);
            pin.setCreatedAt(now);
            pin.setUpdatedAt(now);
        }

        pin = kitchenPinRepository.save(pin);
        logger.info("PIN saved successfully for branchId: {}", branchId);

        // Verify the PIN was saved correctly by reading it back
        Optional<KitchenPin> savedPinOpt = kitchenPinRepository.findByBranchId(branchId);
        if (savedPinOpt.isEmpty()) {
            throw new RuntimeException("Failed to verify PIN was saved to Firebase for branchId: " + branchId);
        }
        pin = savedPinOpt.get(); // Use the saved version to ensure consistency

        KitchenPinInfoDTO dto = new KitchenPinInfoDTO();
        dto.setBranchId(branchId);
        dto.setIsSet(true);
        dto.setCreatedAt(pin.getCreatedAt());
        dto.setLastUpdatedAt(pin.getUpdatedAt());
        dto.setMaskedPin(maskPin(pin.getHashedPin()));
        // DO NOT return full PIN when setting manually (admin should know what they
        // set)

        return dto;
    }

    @Override
    public KitchenPinInfoDTO generateRandomPinForBranch(Long branchId) {
        logger.info("Generating random PIN for branchId: {}", branchId);
        validateBranchExists(branchId);

        // Generate cryptographically secure 6-digit PIN (000000-999999)
        String randomPin = generateSecurePin();
        logger.debug("Generated random PIN for branchId: {} (masked)", branchId);
        String hashedPin = passwordEncoder.encode(randomPin);
        Instant now = Instant.now();

        Optional<KitchenPin> existingOpt = kitchenPinRepository.findByBranchId(branchId);
        KitchenPin pin;
        if (existingOpt.isPresent()) {
            pin = existingOpt.get();
            logger.debug("Updating existing PIN for branchId: {}", branchId);
            pin.setHashedPin(hashedPin);
            pin.setUpdatedAt(now);
        } else {
            logger.debug("Creating new PIN for branchId: {}", branchId);
            pin = new KitchenPin();
            pin.setBranchId(branchId);
            pin.setHashedPin(hashedPin);
            pin.setCreatedAt(now);
            pin.setUpdatedAt(now);
        }

        pin = kitchenPinRepository.save(pin);
        logger.info("Random PIN saved successfully for branchId: {}", branchId);

        // Verify the PIN was saved correctly by reading it back
        Optional<KitchenPin> savedPinOpt = kitchenPinRepository.findByBranchId(branchId);
        if (savedPinOpt.isEmpty()) {
            throw new RuntimeException("Failed to verify PIN was saved to Firebase for branchId: " + branchId);
        }
        pin = savedPinOpt.get(); // Use the saved version to ensure consistency

        KitchenPinInfoDTO dto = new KitchenPinInfoDTO();
        dto.setBranchId(branchId);
        dto.setIsSet(true);
        dto.setCreatedAt(pin.getCreatedAt());
        dto.setLastUpdatedAt(pin.getUpdatedAt());
        dto.setMaskedPin(maskPin(pin.getHashedPin()));
        dto.setPin(randomPin); // Return full PIN ONCE - this is the only time it's returned
        // Document in code: This is the ONLY time the full PIN is returned to the
        // client.

        return dto;
    }

    @Override
    public KdsLoginResponseDTO verifyPinAndCreateSession(Long branchId, String rawPin) {
        logger.debug("Verifying PIN for branchId: {}", branchId);
        validateBranchExists(branchId);
        validatePinFormat(rawPin);

        Optional<KitchenPin> pinOpt = kitchenPinRepository.findByBranchId(branchId);
        if (pinOpt.isEmpty()) {
            logger.warn("PIN verification failed: No PIN found for branchId: {}", branchId);
            // Generic error message to avoid leaking whether PIN is set
            throw new UnauthorizedException("Invalid PIN");
        }

        KitchenPin pin = pinOpt.get();
        if (!passwordEncoder.matches(rawPin, pin.getHashedPin())) {
            logger.warn("PIN verification failed: Incorrect PIN for branchId: {}", branchId);
            // Generic error message
            throw new UnauthorizedException("Invalid PIN");
        }

        logger.info("PIN verified successfully for branchId: {}, creating KDS session", branchId);

        // Create KDS session
        String token = UUID.randomUUID().toString();
        String sessionId = UUID.randomUUID().toString();
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(SESSION_DURATION_HOURS * 3600L);

        KitchenSession session = new KitchenSession();
        session.setId(sessionId);
        session.setBranchId(branchId);
        session.setToken(token);
        session.setCreatedAt(now);
        session.setExpiresAt(expiresAt);
        session.setActive(true);

        session = kitchenSessionRepository.save(session);
        logger.info("KDS session created: sessionId={}, token={}, branchId={}, expiresAt={}",
                sessionId, token, branchId, expiresAt);

        KdsLoginResponseDTO response = new KdsLoginResponseDTO();
        response.setBranchId(branchId);
        response.setKdsToken(token);
        response.setExpiresAt(expiresAt);

        return response;
    }

    @Override
    public void assertKdsTokenAllowsBranchAccess(Long branchId, String kdsToken) {
        logger.info("[KDS-DEBUG] Validating token={}, branchId={}", kdsToken, branchId);

        if (kdsToken == null || kdsToken.isBlank()) {
            logger.warn("[KDS-DEBUG] Token validation failed: token is null or blank");
            throw new KitchenPinRequiredException(branchId, "KDS token is required");
        }

        Optional<KitchenSession> sessionOpt = kitchenSessionRepository.findByToken(kdsToken);
        if (sessionOpt.isEmpty()) {
            logger.warn("[KDS-DEBUG] Token lookup FAILED for token={}", kdsToken);
            throw new KitchenPinRequiredException(branchId, "Invalid KDS token");
        }

        KitchenSession session = sessionOpt.get();
        logger.info("[KDS-DEBUG] Token lookup SUCCESS: sessionId={}, sessionBranch={}, active={}, expiresAt={}",
                session.getId(), session.getBranchId(), session.getActive(), session.getExpiresAt());

        // Check if session is active
        if (session.getActive() == null || !session.getActive()) {
            logger.warn("[KDS-DEBUG] Token validation failed: session deactivated (sessionId: {})", session.getId());
            throw new KitchenPinRequiredException(branchId, "KDS session has been deactivated");
        }

        // Check if session is expired
        if (session.getExpiresAt() == null || session.getExpiresAt().isBefore(Instant.now())) {
            logger.warn("[KDS-DEBUG] Token validation failed: session expired (sessionId: {}, expiresAt: {})",
                    session.getId(), session.getExpiresAt());
            throw new KitchenPinRequiredException(branchId, "KDS session has expired");
        }

        // Check branch match
        if (!branchId.equals(session.getBranchId())) {
            logger.warn("[KDS-DEBUG] Token validation failed: branch mismatch (expected: {}, found: {}, sessionId: {})",
                    branchId, session.getBranchId(), session.getId());
            throw new AccessDeniedException("KDS token does not grant access to this branch");
        }

        logger.info("[KDS-DEBUG] Token validation SUCCESS for branchId: {}", branchId);
    }

    private void validateBranchExists(Long branchId) {
        if (branchId == null) {
            throw new BadRequestException("Branch ID is required");
        }
        if (branchRepository.findById(branchId).isEmpty()) {
            throw new ResourceNotFoundException("Branch not found with ID: " + branchId);
        }
    }

    private void validatePinFormat(String pin) {
        if (pin == null || pin.length() != PIN_LENGTH) {
            throw new BadRequestException("PIN must be exactly " + PIN_LENGTH + " digits");
        }
        if (!pin.matches("^[0-9]+$")) {
            throw new BadRequestException("PIN must contain only numeric digits");
        }
    }

    private String generateSecurePin() {
        // Generate 6-digit PIN (000000-999999)
        int pinValue = SECURE_RANDOM.nextInt(1000000);
        return String.format("%06d", pinValue);
    }

    private String maskPin(String hashedPin) {
        // Simple masking: show last 2 digits as "••••56"
        // Since we don't store the original PIN, we'll use a placeholder
        // In a real implementation, you might want to store a masked version separately
        // For now, return a generic mask
        return "••••••";
    }

    @Override
    public KdsAuthStatusDTO checkKdsAuthStatus(Long branchId, String kdsToken) {
        logger.debug("Checking KDS auth status for branchId: {}", branchId);

        // If no token provided, not authorized
        if (kdsToken == null || kdsToken.isBlank()) {
            logger.debug("No KDS token provided for branchId: {}", branchId);
            return new KdsAuthStatusDTO(false, branchId);
        }

        // Try to find session by token
        Optional<KitchenSession> sessionOpt = kitchenSessionRepository.findByToken(kdsToken);
        if (sessionOpt.isEmpty()) {
            logger.debug("KDS token not found for branchId: {}", branchId);
            return new KdsAuthStatusDTO(false, branchId);
        }

        KitchenSession session = sessionOpt.get();

        // Check if session is active
        if (session.getActive() == null || !session.getActive()) {
            logger.debug("KDS session is deactivated for branchId: {}", branchId);
            return new KdsAuthStatusDTO(false, branchId);
        }

        // Check if session is expired
        if (session.getExpiresAt() == null || session.getExpiresAt().isBefore(Instant.now())) {
            logger.debug("KDS session expired for branchId: {}", branchId);
            return new KdsAuthStatusDTO(false, branchId);
        }

        // Check branch match
        if (!branchId.equals(session.getBranchId())) {
            logger.debug("KDS token branch mismatch: expected {}, found {}", branchId, session.getBranchId());
            return new KdsAuthStatusDTO(false, branchId);
        }

        logger.debug("KDS auth status check passed for branchId: {}", branchId);
        return new KdsAuthStatusDTO(true, branchId);
    }
}
