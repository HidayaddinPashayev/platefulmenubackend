package com.Plateful.Plateful.modules.kitchen.web;

import com.Plateful.Plateful.dto.VerifyPinRequestWithBranch;
import com.Plateful.Plateful.dto.VerifyPinResponseDTO;
import com.Plateful.Plateful.modules.kitchen.application.KitchenAccessService;
import com.Plateful.Plateful.modules.kitchen.application.KdsAuthConstants;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;

/**
 * Controller for Kitchen PIN verification (new endpoint with branchId in body).
 * POST /api/kitchen/pin/verify
 */
@RestController
@RequestMapping("/api/kitchen/pin")
public class KitchenPinVerifyController {

    private final KitchenAccessService kitchenAccessService;
    private final boolean kdsCookieSecure;

    @Autowired
    public KitchenPinVerifyController(
            KitchenAccessService kitchenAccessService,
            @Value("${app.kds.cookie.secure:false}") boolean kdsCookieSecure) {
        this.kitchenAccessService = kitchenAccessService;
        this.kdsCookieSecure = kdsCookieSecure;
    }

    /**
     * Verify PIN and create KDS session.
     * Accepts { "branchId": number, "pin": string } in request body.
     * 
     * POST /api/kitchen/pin/verify
     * 
     * On success: Returns 200 { "authorized": true, "branchId": ... } and sets HttpOnly cookie
     * On failure: Returns 401 { "authorized": false, "message": "Wrong PIN", "branchId": ... }
     */
    @PostMapping("/verify")
    public ResponseEntity<VerifyPinResponseDTO> verifyPin(
            @Valid @RequestBody VerifyPinRequestWithBranch request,
            HttpServletResponse servletResponse) {
        
        try {
            var response = kitchenAccessService.verifyPinAndCreateSession(
                    request.getBranchId(), 
                    request.getPin());
            
            // Set HttpOnly cookie
            ResponseCookie cookie = buildKdsSessionCookie(response, request.getBranchId());
            servletResponse.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            
            // Return success response
            VerifyPinResponseDTO responseDTO = new VerifyPinResponseDTO(
                    true,
                    "PIN verified successfully",
                    request.getBranchId()
            );
            return ResponseEntity.ok(responseDTO);
            
        } catch (Exception e) {
            // Return failure response
            VerifyPinResponseDTO responseDTO = new VerifyPinResponseDTO(
                    false,
                    "Wrong PIN",
                    request.getBranchId()
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseDTO);
        }
    }

    private ResponseCookie buildKdsSessionCookie(
            com.Plateful.Plateful.dto.KdsLoginResponseDTO response, 
            Long branchId) {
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

