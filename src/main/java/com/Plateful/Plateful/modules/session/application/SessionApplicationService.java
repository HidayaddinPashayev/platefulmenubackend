package com.Plateful.Plateful.modules.session.application;

import com.Plateful.Plateful.dto.SessionRequestDTO;
import com.Plateful.Plateful.dto.SessionResponseDTO;

public interface SessionApplicationService {

    SessionResponseDTO startSession(SessionRequestDTO request);

    SessionResponseDTO joinSession(SessionRequestDTO request);

    SessionResponseDTO closeSession(String sessionId);

    SessionResponseDTO getCurrentSession(Long tableId);

    SessionResponseDTO getSessionById(String sessionId);

    void closeSession(String sessionId, Long restaurantId, Long branchId, String closedBy);
}

