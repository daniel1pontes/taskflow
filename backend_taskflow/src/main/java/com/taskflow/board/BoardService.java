package com.taskflow.board;

import com.taskflow.board.dto.BoardRequest;
import com.taskflow.exception.BadRequestException;
import com.taskflow.exception.ForbiddenException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.permission.BoardPermissionService;
import com.taskflow.user.User;
import com.taskflow.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BoardService {

    private final BoardRepository boardRepository;
    private final BoardMemberRepository boardMemberRepository;
    private final UserService userService;
    private final BoardPermissionService boardPermissionService;

    public List<Board> listBoards() {
        User currentUser = userService.getCurrentUser();
        return boardRepository.findAllByOwnerOrMember(currentUser.getId());
    }

    @Transactional
    public Board createBoard(BoardRequest request) {
        User currentUser = userService.getCurrentUser();

        Board board = Board.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(currentUser)
                .build();

        Board savedBoard = boardRepository.save(board);

        BoardMember member = BoardMember.builder()
                .board(savedBoard)
                .user(currentUser)
                .role(BoardRole.OWNER)
                .build();

        boardMemberRepository.save(member);

        return savedBoard;
    }

    public Board getBoard(UUID id) {
        User currentUser = userService.getCurrentUser();
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quadro não encontrado."));

        boardPermissionService.checkPermission(id, currentUser.getId(), BoardRole.MEMBER);
        return board;
    }

    @Transactional
    public Board updateBoard(UUID id, BoardRequest request) {
        User currentUser = userService.getCurrentUser();
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quadro não encontrado."));

        boardPermissionService.checkPermission(id, currentUser.getId(), BoardRole.ADMIN);

        board.setName(request.getName());
        board.setDescription(request.getDescription());

        return boardRepository.save(board);
    }

    @Transactional
    public void deleteBoard(UUID id) {
        User currentUser = userService.getCurrentUser();
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quadro não encontrado."));

        boardPermissionService.checkPermission(id, currentUser.getId(), BoardRole.OWNER);

        boardRepository.delete(board);
    }

    public List<BoardMember> listMembers(UUID boardId) {
        User currentUser = userService.getCurrentUser();
        if (!boardRepository.existsById(boardId)) {
            throw new ResourceNotFoundException("Quadro não encontrado.");
        }

        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.MEMBER);
        return boardMemberRepository.findByBoardId(boardId);
    }

    @Transactional
    public void removeMember(UUID boardId, UUID userIdToRemove) {
        User currentUser = userService.getCurrentUser();
        if (!boardRepository.existsById(boardId)) {
            throw new ResourceNotFoundException("Quadro não encontrado.");
        }

        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.ADMIN);

        BoardMember memberToRemove = boardMemberRepository.findByBoardIdAndUserId(boardId, userIdToRemove)
                .orElseThrow(() -> new ResourceNotFoundException("Membro do quadro não encontrado."));

        if (memberToRemove.getRole() == BoardRole.OWNER) {
            throw new BadRequestException("Não é possível remover o criador do quadro.");
        }

        boardMemberRepository.delete(memberToRemove);
    }

    @Transactional
    public void updateMemberRole(UUID boardId, UUID userIdToUpdate, BoardRole role) {
        User currentUser = userService.getCurrentUser();
        if (!boardRepository.existsById(boardId)) {
            throw new ResourceNotFoundException("Quadro não encontrado.");
        }

        boardPermissionService.checkPermission(boardId, currentUser.getId(), BoardRole.OWNER);

        BoardMember memberToUpdate = boardMemberRepository.findByBoardIdAndUserId(boardId, userIdToUpdate)
                .orElseThrow(() -> new ResourceNotFoundException("Membro do quadro não encontrado."));

        if (memberToUpdate.getRole() == BoardRole.OWNER) {
            throw new BadRequestException("Não é possível alterar o papel do criador do quadro.");
        }

        if (role == BoardRole.OWNER) {
            throw new BadRequestException("O papel OWNER só pode ser atribuído na criação do quadro.");
        }

        memberToUpdate.setRole(role);
        boardMemberRepository.save(memberToUpdate);
    }

    @Transactional
    public void leaveBoard(UUID boardId) {
        User currentUser = userService.getCurrentUser();
        if (!boardRepository.existsById(boardId)) {
            throw new ResourceNotFoundException("Quadro não encontrado.");
        }

        BoardMember member = boardMemberRepository.findByBoardIdAndUserId(boardId, currentUser.getId())
                .orElseThrow(() -> new ForbiddenException("Você não é membro deste quadro."));

        if (member.getRole() == BoardRole.OWNER) {
            throw new BadRequestException("O criador do quadro (OWNER) não pode sair do quadro.");
        }

        boardMemberRepository.delete(member);
    }
}
