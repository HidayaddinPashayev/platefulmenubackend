package com.Plateful.Plateful.modules.auth.domain.port;

public interface PasswordHasherPort {
    boolean matches(CharSequence rawPassword, String encodedPassword);

    String encode(CharSequence rawPassword);
}
