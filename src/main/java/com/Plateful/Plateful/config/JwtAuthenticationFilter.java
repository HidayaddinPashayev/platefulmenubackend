package com.Plateful.Plateful.config;

import com.Plateful.Plateful.service.JwtService;
import com.Plateful.Plateful.util.TokenBlacklist;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.Plateful.Plateful.util.RequestContext;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT Authentication Filter
 * Intercepts requests and validates JWT tokens from Authorization: Bearer
 * <token> header
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        final String authorizationHeader = request.getHeader("Authorization");

        String email = null;
        String jwt = null;

        // Extract JWT from Authorization header
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            try {
                // Blacklist check before parsing
                if (TokenBlacklist.contains(jwt)) {
                    jwt = null;
                } else {
                    email = jwtService.extractEmail(jwt);
                }
            } catch (Exception e) {
                // Invalid token - silently continue for public endpoints
                // For protected endpoints, Spring Security will handle 401
                jwt = null;
                email = null;
            }
        }

        // Validate token and set authentication
        if (email != null && jwt != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                String normalizedRole = normalizeRole(jwtService.extractRole(jwt));
                if (normalizedRole == null) {
                    throw new IllegalStateException("JWT does not contain a valid role claim.");
                }
                Long restaurantId = jwtService.extractRestaurantId(jwt);
                Long userId = jwtService.extractUserId(jwt);
                Long branchId = jwtService.extractBranchId(jwt);

                // MULTI-TENANT VALIDATION: restaurantId is mandatory
                if (restaurantId == null) {
                    throw new IllegalArgumentException(
                            "Token missing restaurantId - invalid for multi-tenant architecture");
                }

                // MULTI-TENANT VALIDATION: ADMIN must have branchId
                if ("ROLE_ADMIN".equals(normalizedRole) && branchId == null) {
                    throw new IllegalArgumentException(
                            "Token missing branchId for ADMIN role - invalid for multi-tenant architecture");
                }

                UserDetails userDetails = User.builder()
                        .username(email) // Spring Security uses username, but we store email there
                        .password("")
                        .authorities(Collections.singletonList(new SimpleGrantedAuthority(normalizedRole)))
                        .build();

                if (jwtService.validateToken(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                    RequestContext.setRole(normalizedRole);
                    RequestContext.setRestaurantId(restaurantId);
                    RequestContext.setUserId(userId);
                    RequestContext.setUsername(email); // Store email as username in RequestContext
                    RequestContext.setBranchId(branchId);
                }
            } catch (Exception e) {
                // Token validation failed - clear context
                System.err.println("Error validating JWT: " + e.getMessage());
                jwt = null;
                email = null;
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            RequestContext.clear();
        }
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return null;
        }
        String trimmed = role.trim();
        if (!trimmed.toUpperCase().startsWith("ROLE_")) {
            trimmed = "ROLE_" + trimmed;
        }
        return trimmed.toUpperCase();
    }
}
