package com.taskflow.comment;

import com.taskflow.board.BoardRole;
import com.taskflow.comment.dto.CommentRequest;
import com.taskflow.exception.BadRequestException;
import com.taskflow.exception.ForbiddenException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.permission.BoardPermissionService;
import com.taskflow.task.Task;
import com.taskflow.task.TaskRepository;
import com.taskflow.user.User;
import com.taskflow.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserService userService;
    private final BoardPermissionService boardPermissionService;

    private Task getValidatedTask(UUID boardId, UUID taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada."));

        if (!task.getBoard().getId().equals(boardId)) {
            throw new BadRequestException("Esta tarefa não pertence ao quadro informado.");
        }
        return task;
    }

    public Page<Comment> listComments(UUID boardId, UUID taskId, Pageable pageable) {
        User currentUser = userService.getCurrentUser();
        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.MEMBER);

        Task task = getValidatedTask(boardId, taskId);
        return commentRepository.findByTaskId(task.getId(), pageable);
    }

    @Transactional
    public Comment addComment(UUID boardId, UUID taskId, CommentRequest request) {
        User currentUser = userService.getCurrentUser();
        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.MEMBER);

        Task task = getValidatedTask(boardId, taskId);

        Comment comment = Comment.builder()
                .content(request.getContent())
                .task(task)
                .author(currentUser)
                .build();

        return commentRepository.save(comment);
    }

    @Transactional
    public Comment editComment(UUID boardId, UUID taskId, UUID commentId, CommentRequest request) {
        User currentUser = userService.getCurrentUser();
        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.MEMBER);

        getValidatedTask(boardId, taskId);

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comentário não encontrado."));

        if (!comment.getTask().getId().equals(taskId)) {
            throw new BadRequestException("Este comentário não pertence à tarefa informada.");
        }

        if (!comment.getAuthor().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Apenas o autor pode editar seu próprio comentário.");
        }

        comment.setContent(request.getContent());
        return commentRepository.save(comment);
    }

    @Transactional
    public void deleteComment(UUID boardId, UUID taskId, UUID commentId) {
        User currentUser = userService.getCurrentUser();
        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.MEMBER);

        getValidatedTask(boardId, taskId);

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comentário não encontrado."));

        if (!comment.getTask().getId().equals(taskId)) {
            throw new BadRequestException("Este comentário não pertence à tarefa informada.");
        }

        BoardRole role = boardPermissionService.getRole(boardId, currentUser.getId());
        boolean isAuthor = comment.getAuthor().getId().equals(currentUser.getId());
        boolean isAdminOrOwner = role == BoardRole.ADMIN || role == BoardRole.OWNER;

        if (!isAuthor && !isAdminOrOwner) {
            throw new ForbiddenException("Apenas o autor ou um administrador do quadro podem excluir este comentário.");
        }

        commentRepository.delete(comment);
    }
}
