package com.taskflow.task;

import com.taskflow.board.Board;
import com.taskflow.board.BoardMemberRepository;
import com.taskflow.board.BoardRepository;
import com.taskflow.board.BoardRole;
import com.taskflow.exception.BadRequestException;
import com.taskflow.exception.ForbiddenException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.permission.BoardPermissionService;
import com.taskflow.task.dto.TaskRequest;
import com.taskflow.user.User;
import com.taskflow.user.UserRepository;
import com.taskflow.user.UserService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final BoardRepository boardRepository;
    private final BoardMemberRepository boardMemberRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final BoardPermissionService boardPermissionService;

    public Page<Task> listTasks(
            UUID boardId,
            TaskStatus status,
            Priority priority,
            UUID assigneeId,
            LocalDate dueDateBefore,
            Pageable pageable
    ) {
        User currentUser = userService.getCurrentUser();
        if (!boardRepository.existsById(boardId)) {
            throw new ResourceNotFoundException("Quadro não encontrado.");
        }

        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.MEMBER);

        Specification<Task> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.equal(root.get("board").get("id"), boardId));

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            if (priority != null) {
                predicates.add(criteriaBuilder.equal(root.get("priority"), priority));
            }
            if (assigneeId != null) {
                predicates.add(criteriaBuilder.equal(root.get("assignee").get("id"), assigneeId));
            }
            if (dueDateBefore != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("dueDate"), dueDateBefore));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        return taskRepository.findAll(spec, pageable);
    }

    @Transactional
    public Task createTask(UUID boardId, TaskRequest request) {
        User currentUser = userService.getCurrentUser();
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Quadro não encontrado."));

        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.MEMBER);

        User assignee = null;
        if (request.getAssigneeId() != null) {
            assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Responsável não encontrado."));
            if (!boardMemberRepository.existsByBoardIdAndUserId(boardId, assignee.getId())) {
                throw new BadRequestException("O responsável pela tarefa deve ser um membro ativo do quadro.");
            }
        }

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.PENDING)
                .priority(request.getPriority() != null ? request.getPriority() : Priority.MEDIUM)
                .dueDate(request.getDueDate())
                .board(board)
                .createdBy(currentUser)
                .assignee(assignee)
                .build();

        return taskRepository.save(task);
    }

    public Task getTask(UUID boardId, UUID taskId) {
        User currentUser = userService.getCurrentUser();
        if (!boardRepository.existsById(boardId)) {
            throw new ResourceNotFoundException("Quadro não encontrado.");
        }

        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.MEMBER);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada."));

        if (!task.getBoard().getId().equals(boardId)) {
            throw new BadRequestException("Esta tarefa não pertence ao quadro informado.");
        }

        return task;
    }

    @Transactional
    public Task updateTask(UUID boardId, UUID taskId, TaskRequest request) {
        User currentUser = userService.getCurrentUser();
        Task task = getTask(boardId, taskId);

        // Checar regra: MEMBER (própria) / ADMIN (qualquer)
        checkTaskModificationPermission(boardId, currentUser, task);

        User assignee = task.getAssignee();
        if (request.getAssigneeId() != null) {
            assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Responsável não encontrado."));
            if (!boardMemberRepository.existsByBoardIdAndUserId(boardId, assignee.getId())) {
                throw new BadRequestException("O responsável pela tarefa deve ser um membro ativo do quadro.");
            }
        } else if (request.getAssigneeId() == null && request.getTitle() != null) {
            // Se o request.assigneeId for nulo e for um update completo, remove o assignee
            assignee = null;
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        task.setDueDate(request.getDueDate());
        task.setAssignee(assignee);

        return taskRepository.save(task);
    }

    @Transactional
    public Task updateTaskStatus(UUID boardId, UUID taskId, TaskStatus status) {
        User currentUser = userService.getCurrentUser();
        Task task = getTask(boardId, taskId);

        checkTaskModificationPermission(boardId, currentUser, task);

        task.setStatus(status);
        return taskRepository.save(task);
    }

    @Transactional
    public Task assignTask(UUID boardId, UUID taskId, UUID assigneeId) {
        User currentUser = userService.getCurrentUser();
        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.ADMIN);

        Task task = getTask(boardId, taskId);

        User assignee = null;
        if (assigneeId != null) {
            assignee = userRepository.findById(assigneeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Responsável não encontrado."));
            if (!boardMemberRepository.existsByBoardIdAndUserId(boardId, assignee.getId())) {
                throw new BadRequestException("O responsável pela tarefa deve ser um membro ativo do quadro.");
            }
        }

        task.setAssignee(assignee);
        return taskRepository.save(task);
    }

    @Transactional
    public void deleteTask(UUID boardId, UUID taskId) {
        User currentUser = userService.getCurrentUser();
        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.ADMIN);

        Task task = getTask(boardId, taskId);
        taskRepository.delete(task);
    }

    private void checkTaskModificationPermission(UUID boardId, User currentUser, Task task) {
        BoardRole role = boardPermissionService.getRole(boardId, currentUser.getId());
        if (role == BoardRole.MEMBER) {
            if (!task.getCreatedBy().getId().equals(currentUser.getId())) {
                throw new ForbiddenException("Membros comuns só podem editar ou alterar o status de suas próprias tarefas.");
            }
        }
    }
}
