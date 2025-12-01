package com.Plateful.Plateful.modules.session.web;

import com.Plateful.Plateful.dto.SessionRequestDTO;
import com.Plateful.Plateful.dto.SessionResponseDTO;
import com.Plateful.Plateful.modules.session.application.SessionApplicationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/session")
public class SessionWebController {

    @Autowired
    private SessionApplicationService sessionService;

    @PostMapping("/start")
    public ResponseEntity<SessionResponseDTO> startSession(@Valid @RequestBody SessionRequestDTO request) {
        SessionResponseDTO response = sessionService.startSession(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/join")
    public ResponseEntity<SessionResponseDTO> joinSession(@Valid @RequestBody SessionRequestDTO request) {
        SessionResponseDTO response = sessionService.joinSession(request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/close/{sessionId}")
    public ResponseEntity<SessionResponseDTO> closeSession(@PathVariable String sessionId) {
        SessionResponseDTO response = sessionService.closeSession(sessionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/current")
    public ResponseEntity<SessionResponseDTO> getCurrentSession(@RequestParam Long tableId) {
        SessionResponseDTO response = sessionService.getCurrentSession(tableId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<SessionResponseDTO> getSessionById(@PathVariable String sessionId) {
        SessionResponseDTO response = sessionService.getSessionById(sessionId);
        return ResponseEntity.ok(response);
    }
}

