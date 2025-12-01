package com.Plateful.Plateful.modules.table.web;

import com.Plateful.Plateful.dto.SessionRequestDTO;
import com.Plateful.Plateful.dto.SessionResponseDTO;
import com.Plateful.Plateful.dto.TableSessionEndRequest;
import com.Plateful.Plateful.dto.TableSessionStartRequest;
import com.Plateful.Plateful.dto.TableSessionStatusResponse;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.modules.session.application.SessionApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints exposed to the public QR experience for managing table sessions.
 */
@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class TableSessionWebController {

    private final SessionApplicationService sessionService;

    @PostMapping("/{tableId}/session/start")
    public ResponseEntity<SessionResponseDTO> startTableSession(@PathVariable Long tableId,
                                                                @Valid @RequestBody TableSessionStartRequest request) {
        SessionRequestDTO sessionRequest = new SessionRequestDTO(
                request.getBranchId(),
                tableId,
                request.getSessionOwnerId()
        );
        SessionResponseDTO response = sessionService.startSession(sessionRequest);

        boolean generatedOwnerId = !StringUtils.hasText(request.getSessionOwnerId())
                && StringUtils.hasText(response.getSessionOwnerId())
                && Boolean.TRUE.equals(response.getOwner());
        HttpStatus status = generatedOwnerId ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(response);
    }

    @GetMapping("/{tableId}/session/status")
    public ResponseEntity<TableSessionStatusResponse> getTableSessionStatus(@PathVariable Long tableId) {
        try {
            SessionResponseDTO session = sessionService.getCurrentSession(tableId);
            return ResponseEntity.ok(TableSessionStatusResponse.active(session));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.ok(TableSessionStatusResponse.inactive(tableId));
        }
    }

    @PostMapping("/{tableId}/session/end")
    public ResponseEntity<SessionResponseDTO> endTableSession(@PathVariable Long tableId,
                                                              @Valid @RequestBody TableSessionEndRequest request) {
        sessionService.closeSession(request.getSessionId(), request.getRestaurantId(),
                request.getBranchId(), request.getClosedBy());
        SessionResponseDTO response = sessionService.getSessionById(request.getSessionId());
        return ResponseEntity.ok(response);
    }
}

