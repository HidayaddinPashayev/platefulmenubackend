package com.Plateful.Plateful.modules.kitchen.application;

import com.Plateful.Plateful.exception.KitchenPinRequiredException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Helper component to enforce kitchen endpoint access control.
 * The anonymous kitchen flow now relies solely on the HttpOnly kdsToken cookie.
 */
@Component
public class KitchenEndpointAccessGuard {

    private static final Logger logger = LoggerFactory.getLogger(KitchenEndpointAccessGuard.class);

    private final KitchenAccessService kitchenAccessService;

    @Autowired
    public KitchenEndpointAccessGuard(KitchenAccessService kitchenAccessService) {
        this.kitchenAccessService = kitchenAccessService;
    }

    /**
     * @return true when the kdsToken cookie is missing so the frontend can show the
     *         PIN modal.
     */
    public boolean isAuthenticationRequired(HttpServletRequest request) {
        return !StringUtils.hasText(resolveKdsToken(request));
    }

    /**
     * Assert that the caller has a valid cookie token for the branch.
     */
    public void assertKitchenAccessAllowed(Long branchId, HttpServletRequest request) {
        if (branchId == null) {
            throw new IllegalArgumentException("Branch ID is required");
        }

        String kdsToken = resolveKdsToken(request);
        if (!StringUtils.hasText(kdsToken)) {
            throw new KitchenPinRequiredException(branchId, "KDS token is required");
        }

        logger.debug("Validating kitchen access for branchId: {} via cookie token", branchId);
        kitchenAccessService.assertKdsTokenAllowsBranchAccess(branchId, kdsToken);
        logger.debug("Kitchen cookie token validated for branchId: {}", branchId);
    }

    private String resolveKdsToken(HttpServletRequest request) {
        String cookieToken = extractTokenFromCookies(request);
        if (StringUtils.hasText(cookieToken)) {
            logger.debug("Resolved KDS token from HttpOnly cookie for path: {}",
                    request != null ? request.getRequestURI() : "unknown");
            return cookieToken;
        }
        return null;
    }

    private String extractTokenFromCookies(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        Cookie[] cookies = request.getCookies();
        if (cookies == null || cookies.length == 0) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (cookie == null) {
                continue;
            }
            if (KdsAuthConstants.KDS_TOKEN_COOKIE_NAME.equals(cookie.getName())
                    && StringUtils.hasText(cookie.getValue())) {
                return cookie.getValue();
            }
        }
        return null;
    }

}
