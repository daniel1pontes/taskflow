package com.taskflow.invite;

import com.taskflow.invite.dto.AcceptDeclineRequest;
import com.taskflow.invite.dto.InviteRequest;
import com.taskflow.invite.dto.InviteResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/boards/{boardId}/invites")
@RequiredArgsConstructor
@Tag(name = "Convites", description = "Endpoints para convidar membros para quadros colaborativos")
public class InviteController {

    private final InviteService inviteService;
    private final InviteMapper inviteMapper;

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Criar novo convite para o quadro (ADMIN)")
    public ResponseEntity<InviteResponse> inviteUser(
            @PathVariable UUID boardId,
            @Valid @RequestBody InviteRequest request
    ) {
        BoardInvite invite = inviteService.inviteUser(boardId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(inviteMapper.toResponse(invite));
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar convites pendentes do quadro (ADMIN)")
    public ResponseEntity<List<InviteResponse>> listPendingInvites(@PathVariable UUID boardId) {
        List<BoardInvite> invites = inviteService.listPendingInvites(boardId);
        return ResponseEntity.ok(inviteMapper.toResponseList(invites));
    }

    @DeleteMapping("/{inviteId}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cancelar convite pendente (ADMIN)")
    public ResponseEntity<Void> cancelInvite(
            @PathVariable UUID boardId,
            @PathVariable UUID inviteId
    ) {
        inviteService.cancelInvite(boardId, inviteId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/accept")
    @Operation(summary = "Aceitar convite via token (Público)")
    public ResponseEntity<Void> acceptInvite(
            @PathVariable UUID boardId,
            @Valid @RequestBody AcceptDeclineRequest request
    ) {
        inviteService.acceptInvite(request.getToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/decline")
    @Operation(summary = "Recusar convite via token (Público)")
    public ResponseEntity<Void> declineInvite(
            @PathVariable UUID boardId,
            @Valid @RequestBody AcceptDeclineRequest request
    ) {
        inviteService.declineInvite(request.getToken());
        return ResponseEntity.noContent().build();
    }
}
