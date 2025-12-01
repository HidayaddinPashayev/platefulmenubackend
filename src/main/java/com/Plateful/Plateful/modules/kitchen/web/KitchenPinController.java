package com.Plateful.Plateful.modules.kitchen.web;

import com.Plateful.Plateful.dto.KdsLoginResponseDTO;
import com.Plateful.Plateful.dto.KitchenPinInfoDTO;
import com.Plateful.Plateful.dto.SetPinRequest;
import com.Plateful.Plateful.dto.VerifyPinRequest;
import com.Plateful.Plateful.modules.kitchen.application.KitchenAccessService;
import com.Plateful.Plateful.modules.kitchen.application.KdsAuthConstants;
import com.Plateful.Plateful.util.RequestContext;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Controller for Kitchen PIN management and KDS login.
 * All endpoints are branch-scoped under /api/branches/{branchId}/kitchen/pin
 */
@RestController
@RequestMapping("/api/branches/{branchId}/kitchen/pin")
public class KitchenPinController {

    private final KitchenAccessService kitchenAccessService;
    private final boolean kdsCookieSecure;

    @Autowired
    public KitchenPinController(
            KitchenAccessService kitchenAccessService,
            @Value("${app.kds.cookie.secure:false}") boolean kdsCookieSecure) {
        this.kitchenAccessService = kitchenAccessService;
        this.kdsCookieSecure = kdsCookieSecure;
    }

    /**
     * Get PIN information (masked) for a branch.
     * Only ADMIN (for their own branch) or SUPERADMIN (any branch) can access.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<KitchenPinInfoDTO> getPinInfo(@PathVariable Long branchId) {
        enforceBranchAccessForAdmin(branchId);
        KitchenPinInfoDTO info = kitchenAccessService.getPinInfoForBranch(branchId);
        return ResponseEntity.ok(info);
    }

    /**
     * Set PIN manually for a branch.
     * Only ADMIN (for their own branch) or SUPERADMIN (any branch) can access.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<KitchenPinInfoDTO> setPin(
            @PathVariable Long branchId,
            @Valid @RequestBody SetPinRequest request) {
        enforceBranchAccessForAdmin(branchId);
        KitchenPinInfoDTO info = kitchenAccessService.setPinForBranch(branchId, request.getPin());
        return ResponseEntity.ok(info);
    }

    /**
     * Generate a random PIN for a branch.
     * Returns full PIN ONCE in response (for admin to note down).
     * Only ADMIN (for their own branch) or SUPERADMIN (any branch) can access.
     */
    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<KitchenPinInfoDTO> generatePin(@PathVariable Long branchId) {
        enforceBranchAccessForAdmin(branchId);
        KitchenPinInfoDTO info = kitchenAccessService.generateRandomPinForBranch(branchId);
        return ResponseEntity.ok(info);
    }

    /**
     * Verify PIN and create KDS session (KDS login).
     * This endpoint does NOT require JWT authentication (permitAll in
     * SecurityConfig).
     * Used by kitchen devices (tablets) for initial authentication.
     */
    @PostMapping("/verify")
    public ResponseEntity<KdsLoginResponseDTO> verifyPin(
            @PathVariable Long branchId,
            @Valid @RequestBody VerifyPinRequest request,
            HttpServletResponse servletResponse) {
        // No JWT required - this is the PIN-based login endpoint
        KdsLoginResponseDTO response = kitchenAccessService.verifyPinAndCreateSession(branchId, request.getPin());
        ResponseCookie cookie = buildKdsSessionCookie(response, branchId);
        servletResponse.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ResponseEntity.ok(response);
    }

    /**
     * Enforce branch access for ADMIN role.
     * SUPERADMIN can access any branch.
     * ADMIN can only access their own branch.
     */
    private void enforceBranchAccessForAdmin(Long branchId) {
        String role = RequestContext.getRole();
        if ("ROLE_SUPERADMIN".equals(role)) {
            return; // SUPERADMIN can access any branch
        }
        if ("ROLE_ADMIN".equals(role)) {
            Long contextBranchId = RequestContext.getBranchId();
            if (contextBranchId == null) {
                throw new AccessDeniedException("Branch context is required for ADMIN");
            }
            if (!Objects.equals(contextBranchId, branchId)) {
                throw new AccessDeniedException("ADMIN can only manage PIN for their own branch");
            }
        } else {
            throw new AccessDeniedException("Only ADMIN or SUPERADMIN can manage kitchen PIN");
        }
    }

    private ResponseCookie buildKdsSessionCookie(KdsLoginResponseDTO response, Long branchId) {
        String token = response.getKdsToken();
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("KDS token missing after successful PIN verification");
        }

        long maxAgeSeconds = determineCookieMaxAgeSeconds(response.getExpiresAt());

        // sameSite="None" requires secure=true (HTTPS only)
        // For localhost (HTTP), use "Lax" instead
        String sameSiteValue = kdsCookieSecure ? "None" : "Lax";

        return ResponseCookie.from(KdsAuthConstants.KDS_TOKEN_COOKIE_NAME, token)
                .path("/")
                .httpOnly(true)
                .secure(kdsCookieSecure)
                .sameSite(sameSiteValue)
                .maxAge(maxAgeSeconds)
                .build();
    }

    private long determineCookieMaxAgeSeconds(Instant expiresAt) {
        if (expiresAt == null) {
            return Duration.ofHours(12).getSeconds();
        }
        long seconds = Duration.between(Instant.now(), expiresAt).getSeconds();
        return Math.max(seconds, 0);
    }
}
