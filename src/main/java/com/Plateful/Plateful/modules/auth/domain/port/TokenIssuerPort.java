package com.Plateful.Plateful.modules.auth.domain.port;

import java.util.List;

public interface TokenIssuerPort {
    String generateToken(String email, String role, Long userId, Long restaurantId, Long branchId, List<String> permissions);
}
