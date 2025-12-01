package com.Plateful.Plateful.modules.kitchen.web;

import com.Plateful.Plateful.modules.kitchen.application.KdsAuthConstants;
import com.Plateful.Plateful.modules.kitchen.domain.port.KitchenSessionRepositoryPort;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Debug controller for KDS token diagnostics (development only).
 * Allows checking token status without authentication.
 *
 * WARNING: This endpoint should be disabled in production.
 * Consider adding @Profile("dev") or IP whitelist in production.
 */
@RestController
public class KitchenDebugController {

    private static final Logger logger = LoggerFactory.getLogger(KitchenDebugController.class);

    private final KitchenSessionRepositoryPort kitchenSessionRepository;

    @Autowired
    public KitchenDebugController(KitchenSessionRepositoryPort kitchenSessionRepository) {
        this.kitchenSessionRepository = kitchenSessionRepository;
    }

    /**
     * Branch-scoped diagnostic endpoint that leverages the HttpOnly cookie.
     * Automatically reads the cookie token and includes Firebase session data in the response.
     *
     * GET /api/branches/{branchId}/kitchen/debug/session
     */
    @GetMapping("/api/branches/{branchId}/kitchen/debug/session")
    public ResponseEntity<Map<String, Object>> debugKdsSessionForBranch(
            @PathVariable Long branchId,
            HttpServletRequest request,
            @RequestParam(value = "token", required = false) String overrideToken) {
        return buildDiagnosticResponse(branchId, overrideToken, request);
    }

    /**
     * Legacy token-based diagnostic endpoint retained for backwards compatibility.
     * GET /api/debug/kds/{token}
     */
    @GetMapping("/api/debug/kds/{token}")
    public ResponseEntity<Map<String, Object>> debugKdsToken(@PathVariable String token) {
        return buildDiagnosticResponse(null, token, null);
    }

    private ResponseEntity<Map<String, Object>> buildDiagnosticResponse(
            Long branchId,
            String requestedToken,
            HttpServletRequest request) {

        String cookieToken = extractCookieToken(request);
        String tokenToInspect = StringUtils.hasText(requestedToken) ? requestedToken : cookieToken;

        Map<String, Object> response = new HashMap<>();
        response.put("branchId", branchId);
        response.put("cookieToken", cookieToken);
        response.put("providedToken", requestedToken);
        response.put("lookupToken", tokenToInspect);
        response.put("lookupSource", determineLookupSource(requestedToken, cookieToken));

        if (!StringUtils.hasText(tokenToInspect)) {
            response.put("sessionExists", false);
            response.put("error", "No token provided. Supply ?token= or ensure kdsToken cookie is present.");
            return ResponseEntity.ok(response);
        }

        logger.info("[KDS-DEBUG] Diagnostic check for token: {}", tokenToInspect);

        try {
            Optional<com.Plateful.Plateful.entity.KitchenSession> sessionOpt =
                    kitchenSessionRepository.findByToken(tokenToInspect);

            if (sessionOpt.isEmpty()) {
                response.put("sessionExists", false);
                response.put("sessionId", null);
                response.put("sessionBranchId", null);
                response.put("active", null);
                response.put("expiresAt", null);
                response.put("error", "Token not found in Firebase");
                logger.warn("[KDS-DEBUG] Token not found: {}", tokenToInspect);
                return ResponseEntity.ok(response);
            }

            com.Plateful.Plateful.entity.KitchenSession session = sessionOpt.get();
            response.put("sessionExists", true);
            response.put("sessionId", session.getId());
            response.put("sessionBranchId", session.getBranchId());
            response.put("active", session.getActive());
            response.put("expiresAt", session.getExpiresAt() != null ? session.getExpiresAt().toString() : null);
            response.put("createdAt", session.getCreatedAt() != null ? session.getCreatedAt().toString() : null);

            Instant now = Instant.now();
            boolean isExpired = session.getExpiresAt() != null && session.getExpiresAt().isBefore(now);
            response.put("isExpired", isExpired);
            response.put("isActive", session.getActive() != null && session.getActive() && !isExpired);

            logger.info("[KDS-DEBUG] Token found: sessionId={}, branchId={}, active={}, expired={}",
                    session.getId(), session.getBranchId(), session.getActive(), isExpired);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("[KDS-DEBUG] Error checking token {}: {}", tokenToInspect, e.getMessage(), e);
            response.put("sessionExists", false);
            response.put("error", "Error checking token: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    private String determineLookupSource(String requestedToken, String cookieToken) {
        if (StringUtils.hasText(requestedToken)) {
            return "explicit";
        }
        if (StringUtils.hasText(cookieToken)) {
            return "cookie";
        }
        return "none";
    }

    private String extractCookieToken(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (cookie == null) {
                continue;
            }
            if (KdsAuthConstants.KDS_TOKEN_COOKIE_NAME.equals(cookie.getName()) && StringUtils.hasText(cookie.getValue())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}

