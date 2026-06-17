package com.taskflow.invite;

import com.taskflow.board.*;
import com.taskflow.exception.*;
import com.taskflow.board.*;
import com.taskflow.exception.BadRequestException;
import com.taskflow.exception.InviteExpiredException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.invite.dto.InviteRequest;
import com.taskflow.permission.BoardPermissionService;
import com.taskflow.user.User;
import com.taskflow.user.UserRepository;
import com.taskflow.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InviteService {

    private final InviteRepository inviteRepository;
    private final BoardRepository boardRepository;
    private final BoardMemberRepository boardMemberRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final BoardPermissionService boardPermissionService;

    @Transactional
    public BoardInvite inviteUser(UUID boardId, InviteRequest request) {
        User currentUser = userService.getCurrentUser();
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Quadro não encontrado."));

        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.ADMIN);

        // Verifica se o usuário já é membro do quadro
        if (boardMemberRepository.existsByBoardIdAndUserEmail(boardId, request.getEmail())) {
            throw new BadRequestException("Este usuário já é membro do quadro.");
        }

        // Verifica se já existe um convite pendente ativo
        inviteRepository.findByBoardIdAndEmailAndStatus(boardId, request.getEmail(), InviteStatus.PENDING)
                .ifPresent(inv -> {
                    if (inv.getExpiresAt().isAfter(LocalDateTime.now())) {
                        throw new BadRequestException("Já existe um convite pendente para este e-mail neste quadro.");
                    } else {
                        // Atualiza convite antigo expirado
                        inv.setStatus(InviteStatus.EXPIRED);
                        inviteRepository.save(inv);
                    }
                });

        BoardInvite invite = BoardInvite.builder()
                .board(board)
                .invitedBy(currentUser)
                .email(request.getEmail())
                .status(InviteStatus.PENDING)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .build();

        return inviteRepository.save(invite);
    }

    public List<BoardInvite> listPendingInvites(UUID boardId) {
        User currentUser = userService.getCurrentUser();
        if (!boardRepository.existsById(boardId)) {
            throw new ResourceNotFoundException("Quadro não encontrado.");
        }

        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.ADMIN);

        // Limpa/atualiza convites expirados sob demanda
        List<BoardInvite> invites = inviteRepository.findByBoardIdAndStatus(boardId, InviteStatus.PENDING);
        for (BoardInvite invite : invites) {
            if (invite.getExpiresAt().isBefore(LocalDateTime.now())) {
                invite.setStatus(InviteStatus.EXPIRED);
                inviteRepository.save(invite);
            }
        }

        // Retorna apenas os pendentes de fato
        return inviteRepository.findByBoardIdAndStatus(boardId, InviteStatus.PENDING);
    }

    @Transactional
    public void cancelInvite(UUID boardId, UUID inviteId) {
        User currentUser = userService.getCurrentUser();
        if (!boardRepository.existsById(boardId)) {
            throw new ResourceNotFoundException("Quadro não encontrado.");
        }

        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.ADMIN);

        BoardInvite invite = inviteRepository.findById(inviteId)
                .orElseThrow(() -> new ResourceNotFoundException("Convite não encontrado."));

        if (!invite.getBoard().getId().equals(boardId)) {
            throw new BadRequestException("Este convite não pertence a este quadro.");
        }

        inviteRepository.delete(invite);
    }

    @Transactional
    public void acceptInvite(String token) {
        BoardInvite invite = inviteRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Convite não encontrado."));

        if (invite.getStatus() != InviteStatus.PENDING) {
            throw new InviteExpiredException("Este convite não está mais pendente.");
        }

        if (invite.getExpiresAt().isBefore(LocalDateTime.now())) {
            invite.setStatus(InviteStatus.EXPIRED);
            inviteRepository.save(invite);
            throw new InviteExpiredException("Este convite expirou.");
        }

        User user = userRepository.findByEmail(invite.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não cadastrado. Por favor, cadastre-se com o e-mail: " + invite.getEmail() + " antes de aceitar o convite."));

        if (!boardMemberRepository.existsByBoardIdAndUserId(invite.getBoard().getId(), user.getId())) {
            BoardMember newMember = BoardMember.builder()
                    .board(invite.getBoard())
                    .user(user)
                    .role(BoardRole.MEMBER)
                    .build();
            boardMemberRepository.save(newMember);
        }

        invite.setStatus(InviteStatus.ACCEPTED);
        inviteRepository.save(invite);
    }

    @Transactional
    public void declineInvite(String token) {
        BoardInvite invite = inviteRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Convite não encontrado."));

        if (invite.getStatus() != InviteStatus.PENDING) {
            throw new InviteExpiredException("Este convite não está mais pendente.");
        }

        if (invite.getExpiresAt().isBefore(LocalDateTime.now())) {
            invite.setStatus(InviteStatus.EXPIRED);
            inviteRepository.save(invite);
            throw new InviteExpiredException("Este convite expirou.");
        }

        invite.setStatus(InviteStatus.DECLINED);
        inviteRepository.save(invite);
    }
}
