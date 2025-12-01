package com.Plateful.Plateful.modules.auth.application;

import com.Plateful.Plateful.dto.LoginRequest;
import com.Plateful.Plateful.dto.LoginResponse;

public interface AuthApplicationService {
    LoginResponse login(LoginRequest loginRequest);
}
