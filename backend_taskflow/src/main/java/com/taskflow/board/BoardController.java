package com.taskflow.board;

import com.taskflow.board.dto.BoardMemberResponse;
import com.taskflow.board.dto.BoardRequest;
import com.taskflow.board.dto.BoardResponse;
import com.taskflow.board.dto.UpdateRoleRequest;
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
@RequestMapping("/api/boards")
@RequiredArgsConstructor
@Tag(name = "Quadros", description = "Endpoints para gerenciamento de quadros colaborativos e membros")
@SecurityRequirement(name = "bearerAuth")
public class BoardController {

    private final BoardService boardService;
    private final BoardMapper boardMapper;

    @GetMapping
    @Operation(summary = "Listar quadros do usuário (como criador ou membro)")
    public ResponseEntity<List<BoardResponse>> listBoards() {
        List<Board> boards = boardService.listBoards();
        return ResponseEntity.ok(boardMapper.toResponseList(boards));
    }

    @PostMapping
    @Operation(summary = "Criar novo quadro")
    public ResponseEntity<BoardResponse> createBoard(@Valid @RequestBody BoardRequest request) {
        Board board = boardService.createBoard(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(boardMapper.toResponse(board));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter detalhes do quadro")
    public ResponseEntity<BoardResponse> getBoard(@PathVariable UUID id) {
        Board board = boardService.getBoard(id);
        return ResponseEntity.ok(boardMapper.toResponse(board));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar nome e descrição do quadro (ADMIN)")
    public ResponseEntity<BoardResponse> updateBoard(
            @PathVariable UUID id,
            @Valid @RequestBody BoardRequest request
    ) {
        Board updated = boardService.updateBoard(id, request);
        return ResponseEntity.ok(boardMapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir quadro e todos os dados relacionados (OWNER)")
    public ResponseEntity<Void> deleteBoard(@PathVariable UUID id) {
        boardService.deleteBoard(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/members")
    @Operation(summary = "Listar membros do quadro e seus papéis")
    public ResponseEntity<List<BoardMemberResponse>> listMembers(@PathVariable UUID id) {
        List<BoardMember> members = boardService.listMembers(id);
        return ResponseEntity.ok(boardMapper.toMemberResponseList(members));
    }

    @DeleteMapping("/{id}/members/{userId}")
    @Operation(summary = "Remover membro do quadro (ADMIN)")
    public ResponseEntity<Void> removeMember(@PathVariable UUID id, @PathVariable UUID userId) {
        boardService.removeMember(id, userId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/members/{userId}/role")
    @Operation(summary = "Alterar papel do membro (OWNER)")
    public ResponseEntity<Void> updateMemberRole(
            @PathVariable UUID id,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateRoleRequest request
    ) {
        boardService.updateMemberRole(id, userId, request.getRole());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/leave")
    @Operation(summary = "Sair do quadro")
    public ResponseEntity<Void> leaveBoard(@PathVariable UUID id) {
        boardService.leaveBoard(id);
        return ResponseEntity.noContent().build();
    }
}
