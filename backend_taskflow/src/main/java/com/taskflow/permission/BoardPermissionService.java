package com.taskflow.permission;

import com.taskflow.board.BoardMember;
import com.taskflow.board.BoardMemberRepository;
import com.taskflow.board.BoardRole;
import com.taskflow.exception.ForbiddenException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BoardPermissionService {

    private final BoardMemberRepository boardMemberRepository;

    public BoardRole getRole(UUID boardId, UUID userId) {
        return boardMemberRepository.findByBoardIdAndUserId(boardId, userId)
                .map(BoardMember::getRole)
                .orElseThrow(() -> new ForbiddenException("Você não é membro deste quadro."));
    }

    public void checkPermission(UUID boardId, UUID userId, BoardRole minimumRole) {
        BoardRole userRole = getRole(boardId, userId);
        if (getRoleLevel(userRole) < getRoleLevel(minimumRole)) {
            throw new ForbiddenException("Permissão insuficiente. Nível mínimo necessário: " + minimumRole);
        }
    }

    private int getRoleLevel(BoardRole role) {
        return switch (role) {
            case OWNER -> 3;
            case ADMIN -> 2;
            case MEMBER -> 1;
        };
    }
}
