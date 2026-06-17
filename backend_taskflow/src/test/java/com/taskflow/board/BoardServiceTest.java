package com.taskflow.board;

import com.taskflow.board.dto.BoardRequest;
import com.taskflow.permission.BoardPermissionService;
import com.taskflow.user.User;
import com.taskflow.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BoardServiceTest {

    @Mock
    private BoardRepository boardRepository;

    @Mock
    private BoardMemberRepository boardMemberRepository;

    @Mock
    private UserService userService;

    @Mock
    private BoardPermissionService boardPermissionService;

    @InjectMocks
    private BoardService boardService;

    private User currentUser;
    private BoardRequest boardRequest;
    private Board board;

    @BeforeEach
    void setUp() {
        currentUser = User.builder()
                .id(UUID.randomUUID())
                .name("Daniel")
                .email("daniel@example.com")
                .password("encodedPassword")
                .build();

        boardRequest = BoardRequest.builder()
                .name("Projeto Alpha")
                .description("Descrição do Alpha")
                .build();

        board = Board.builder()
                .id(UUID.randomUUID())
                .name(boardRequest.getName())
                .description(boardRequest.getDescription())
                .owner(currentUser)
                .build();
    }

    @Test
    void createBoard_ShouldSaveBoardAndAddOwnerAsMember() {
        when(userService.getCurrentUser()).thenReturn(currentUser);
        when(boardRepository.save(any(Board.class))).thenReturn(board);

        Board created = boardService.createBoard(boardRequest);

        assertNotNull(created);
        assertEquals(board.getName(), created.getName());
        verify(boardRepository, times(1)).save(any(Board.class));
        verify(boardMemberRepository, times(1)).save(any(BoardMember.class));
    }

    @Test
    void getBoard_ShouldReturnBoardWhenUserIsMember() {
        UUID boardId = board.getId();
        when(userService.getCurrentUser()).thenReturn(currentUser);
        when(boardRepository.findById(boardId)).thenReturn(Optional.of(board));

        Board result = boardService.getBoard(boardId);

        assertNotNull(result);
        assertEquals(board.getName(), result.getName());
        verify(boardPermissionService, times(1)).checkPermission(boardId, currentUser.getId(), BoardRole.MEMBER);
    }
}
