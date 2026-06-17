package com.taskflow.invite;

import com.taskflow.board.*;
import com.taskflow.board.Board;
import com.taskflow.board.BoardMember;
import com.taskflow.board.BoardMemberRepository;
import com.taskflow.board.BoardRepository;
import com.taskflow.exception.BadRequestException;
import com.taskflow.invite.dto.InviteRequest;
import com.taskflow.permission.BoardPermissionService;
import com.taskflow.user.User;
import com.taskflow.user.UserRepository;
import com.taskflow.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InviteServiceTest {

    @Mock
    private InviteRepository inviteRepository;

    @Mock
    private BoardRepository boardRepository;

    @Mock
    private BoardMemberRepository boardMemberRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Mock
    private BoardPermissionService boardPermissionService;

    @InjectMocks
    private InviteService inviteService;

    private User currentUser;
    private User invitee;
    private Board board;
    private InviteRequest inviteRequest;

    @BeforeEach
    void setUp() {
        currentUser = User.builder()
                .id(UUID.randomUUID())
                .name("Daniel")
                .email("daniel@example.com")
                .build();

        invitee = User.builder()
                .id(UUID.randomUUID())
                .name("Guest")
                .email("guest@example.com")
                .build();

        board = Board.builder()
                .id(UUID.randomUUID())
                .name("Board Colaborativo")
                .owner(currentUser)
                .build();

        inviteRequest = InviteRequest.builder()
                .email("guest@example.com")
                .build();
    }

    @Test
    void inviteUser_ShouldCreateInviteSuccessfully() {
        when(userService.getCurrentUser()).thenReturn(currentUser);
        when(boardRepository.findById(board.getId())).thenReturn(Optional.of(board));
        when(boardMemberRepository.existsByBoardIdAndUserEmail(board.getId(), inviteRequest.getEmail())).thenReturn(false);
        when(inviteRepository.findByBoardIdAndEmailAndStatus(board.getId(), inviteRequest.getEmail(), InviteStatus.PENDING))
                .thenReturn(Optional.empty());

        BoardInvite expectedInvite = BoardInvite.builder()
                .board(board)
                .invitedBy(currentUser)
                .email(inviteRequest.getEmail())
                .status(InviteStatus.PENDING)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .build();

        when(inviteRepository.save(any(BoardInvite.class))).thenReturn(expectedInvite);

        BoardInvite invite = inviteService.inviteUser(board.getId(), inviteRequest);

        assertNotNull(invite);
        assertEquals(inviteRequest.getEmail(), invite.getEmail());
        verify(inviteRepository, times(1)).save(any(BoardInvite.class));
    }

    @Test
    void inviteUser_ShouldThrowBadRequest_WhenUserIsAlreadyMember() {
        when(userService.getCurrentUser()).thenReturn(currentUser);
        when(boardRepository.findById(board.getId())).thenReturn(Optional.of(board));
        when(boardMemberRepository.existsByBoardIdAndUserEmail(board.getId(), inviteRequest.getEmail())).thenReturn(true);

        assertThrows(BadRequestException.class, () -> inviteService.inviteUser(board.getId(), inviteRequest));
    }

    @Test
    void acceptInvite_ShouldAddUserAsMember_WhenValid() {
        String token = "someToken";
        BoardInvite invite = BoardInvite.builder()
                .id(UUID.randomUUID())
                .board(board)
                .email("guest@example.com")
                .status(InviteStatus.PENDING)
                .expiresAt(LocalDateTime.now().plusDays(1))
                .build();

        when(inviteRepository.findByToken(token)).thenReturn(Optional.of(invite));
        when(userRepository.findByEmail("guest@example.com")).thenReturn(Optional.of(invitee));
        when(boardMemberRepository.existsByBoardIdAndUserId(board.getId(), invitee.getId())).thenReturn(false);

        inviteService.acceptInvite(token);

        assertEquals(InviteStatus.ACCEPTED, invite.getStatus());
        verify(boardMemberRepository, times(1)).save(any(BoardMember.class));
        verify(inviteRepository, times(1)).save(invite);
    }
}
