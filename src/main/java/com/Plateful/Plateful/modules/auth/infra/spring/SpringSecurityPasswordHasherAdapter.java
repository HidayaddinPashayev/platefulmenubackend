package com.Plateful.Plateful.modules.auth.infra.spring;

import com.Plateful.Plateful.modules.auth.domain.port.PasswordHasherPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SpringSecurityPasswordHasherAdapter implements PasswordHasherPort {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    @Override
    public String encode(CharSequence rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
}
