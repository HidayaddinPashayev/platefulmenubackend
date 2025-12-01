package com.Plateful.Plateful.modules.auth.infra.jwt;

import com.Plateful.Plateful.modules.auth.domain.port.TokenIssuerPort;
import com.Plateful.Plateful.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JWTTokenIssuerAdapter implements TokenIssuerPort {

    @Autowired
    private JwtService jwtService;

    @Override
    public String generateToken(String email, String role, Long userId, Long restaurantId, Long branchId, List<String> permissions) {
        return jwtService.generateToken(email, role, userId, restaurantId, branchId, permissions);
    }
}
