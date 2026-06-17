package com.taskflow.task;

import com.taskflow.task.dto.AssigneeRequest;
import com.taskflow.task.dto.StatusRequest;
import com.taskflow.task.dto.TaskRequest;
import com.taskflow.task.dto.TaskResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/boards/{boardId}/tasks")
@RequiredArgsConstructor
@Tag(name = "Tarefas", description = "Endpoints para gerenciamento de tarefas dentro de um quadro")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    @GetMapping
    @Operation(summary = "Listar tarefas do quadro (paginado, com filtros)")
    public ResponseEntity<Page<TaskResponse>> listTasks(
            @PathVariable UUID boardId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) UUID assigneeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDateBefore,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<Task> tasks = taskService.listTasks(boardId, status, priority, assigneeId, dueDateBefore, pageable);
        return ResponseEntity.ok(tasks.map(taskMapper::toResponse));
    }

    @PostMapping
    @Operation(summary = "Criar tarefa no quadro")
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable UUID boardId,
            @Valid @RequestBody TaskRequest request
    ) {
        Task task = taskService.createTask(boardId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(taskMapper.toResponse(task));
    }

    @GetMapping("/{taskId}")
    @Operation(summary = "Obter detalhes da tarefa")
    public ResponseEntity<TaskResponse> getTask(
            @PathVariable UUID boardId,
            @PathVariable UUID taskId
    ) {
        Task task = taskService.getTask(boardId, taskId);
        return ResponseEntity.ok(taskMapper.toResponse(task));
    }

    @PutMapping("/{taskId}")
    @Operation(summary = "Atualizar tarefa (MEMBER própria / ADMIN qualquer)")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable UUID boardId,
            @PathVariable UUID taskId,
            @Valid @RequestBody TaskRequest request
    ) {
        Task updated = taskService.updateTask(boardId, taskId, request);
        return ResponseEntity.ok(taskMapper.toResponse(updated));
    }

    @PatchMapping("/{taskId}/status")
    @Operation(summary = "Alterar status da tarefa (MEMBER própria / ADMIN qualquer)")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable UUID boardId,
            @PathVariable UUID taskId,
            @Valid @RequestBody StatusRequest request
    ) {
        Task updated = taskService.updateTaskStatus(boardId, taskId, request.getStatus());
        return ResponseEntity.ok(taskMapper.toResponse(updated));
    }

    @PatchMapping("/{taskId}/assign")
    @Operation(summary = "Atribuir tarefa a um membro (ADMIN)")
    public ResponseEntity<TaskResponse> assignTask(
            @PathVariable UUID boardId,
            @PathVariable UUID taskId,
            @Valid @RequestBody AssigneeRequest request
    ) {
        Task updated = taskService.assignTask(boardId, taskId, request.getAssigneeId());
        return ResponseEntity.ok(taskMapper.toResponse(updated));
    }

    @DeleteMapping("/{taskId}")
    @Operation(summary = "Excluir tarefa (ADMIN)")
    public ResponseEntity<Void> deleteTask(
            @PathVariable UUID boardId,
            @PathVariable UUID taskId
    ) {
        taskService.deleteTask(boardId, taskId);
        return ResponseEntity.noContent().build();
    }
}
