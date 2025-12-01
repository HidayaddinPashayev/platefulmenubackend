package com.Plateful.Plateful.modules.kitchen.web;

import com.Plateful.Plateful.dto.KdsAuthStatusDTO;
import com.Plateful.Plateful.modules.kitchen.application.KitchenAccessService;
import com.Plateful.Plateful.modules.kitchen.application.KdsAuthConstants;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for KDS authentication status checks.
 * Used by frontend to determine if user is authorized without redirecting.
 */
@RestController
@RequestMapping("/api/kitchen/auth")
public class KitchenAuthController {

    private final KitchenAccessService kitchenAccessService;

    @Autowired
    public KitchenAuthController(KitchenAccessService kitchenAccessService) {
        this.kitchenAccessService = kitchenAccessService;
    }

    /**
     * Check current KDS authentication status.
     * Reads the kdsToken HttpOnly cookie and validates it.
     * 
     * GET /api/kitchen/auth/status?branchId={id}
     * 
     * @param branchId The branch ID to check authorization for
     * @param request HTTP request (to read cookies)
     * @return 200 OK with { "authorized": true/false, "branchId": ... }
     */
    @GetMapping("/status")
    public ResponseEntity<KdsAuthStatusDTO> checkAuthStatus(
            @RequestParam Long branchId,
            HttpServletRequest request) {
        
        String kdsToken = extractKdsTokenFromRequest(request);
        
        if (!StringUtils.hasText(kdsToken)) {
            return ResponseEntity.ok(new KdsAuthStatusDTO(false, branchId));
        }

        KdsAuthStatusDTO status = kitchenAccessService.checkKdsAuthStatus(branchId, kdsToken);
        return ResponseEntity.ok(status);
    }

    private String extractKdsTokenFromRequest(HttpServletRequest request) {
        if (request == null || request.getCookies() == null) {
            return null;
        }

        for (Cookie cookie : request.getCookies()) {
            if (cookie != null 
                    && KdsAuthConstants.KDS_TOKEN_COOKIE_NAME.equals(cookie.getName())
                    && StringUtils.hasText(cookie.getValue())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}

