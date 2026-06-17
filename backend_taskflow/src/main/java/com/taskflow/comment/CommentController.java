package com.taskflow.comment;

import com.taskflow.comment.dto.CommentRequest;
import com.taskflow.comment.dto.CommentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/boards/{boardId}/tasks/{taskId}/comments")
@RequiredArgsConstructor
@Tag(name = "Comentários", description = "Endpoints para comentários em tarefas")
@SecurityRequirement(name = "bearerAuth")
public class CommentController {

    private final CommentService commentService;
    private final CommentMapper commentMapper;

    @GetMapping
    @Operation(summary = "Listar comentários da tarefa (paginado)")
    public ResponseEntity<Page<CommentResponse>> listComments(
            @PathVariable UUID boardId,
            @PathVariable UUID taskId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<Comment> comments = commentService.listComments(boardId, taskId, pageable);
        return ResponseEntity.ok(comments.map(commentMapper::toResponse));
    }

    @PostMapping
    @Operation(summary = "Adicionar comentário na tarefa")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable UUID boardId,
            @PathVariable UUID taskId,
            @Valid @RequestBody CommentRequest request
    ) {
        Comment comment = commentService.addComment(boardId, taskId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(commentMapper.toResponse(comment));
    }

    @PutMapping("/{commentId}")
    @Operation(summary = "Editar comentário (somente autor)")
    public ResponseEntity<CommentResponse> editComment(
            @PathVariable UUID boardId,
            @PathVariable UUID taskId,
            @PathVariable UUID commentId,
            @Valid @RequestBody CommentRequest request
    ) {
        Comment updated = commentService.editComment(boardId, taskId, commentId, request);
        return ResponseEntity.ok(commentMapper.toResponse(updated));
    }

    @DeleteMapping("/{commentId}")
    @Operation(summary = "Excluir comentário (autor ou ADMIN)")
    public ResponseEntity<Void> deleteComment(
            @PathVariable UUID boardId,
            @PathVariable UUID taskId,
            @PathVariable UUID commentId
    ) {
        commentService.deleteComment(boardId, taskId, commentId);
        return ResponseEntity.noContent().build();
    }
}
