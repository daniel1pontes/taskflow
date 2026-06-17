package com.taskflow.user;

import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.user.dto.UserRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(UUID.randomUUID())
                .name("Daniel")
                .email("daniel@example.com")
                .password("oldPassword")
                .build();
    }

    private void mockSecurityContext(String email) {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(email);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void getCurrentUser_ShouldReturnUser_WhenExists() {
        mockSecurityContext("daniel@example.com");
        when(userRepository.findByEmail("daniel@example.com")).thenReturn(Optional.of(user));

        User result = userService.getCurrentUser();

        assertNotNull(result);
        assertEquals("Daniel", result.getName());
    }

    @Test
    void getCurrentUser_ShouldThrowException_WhenNotFound() {
        mockSecurityContext("daniel@example.com");
        when(userRepository.findByEmail("daniel@example.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getCurrentUser());
    }

    @Test
    void updateMe_ShouldUpdateNameAndPassword() {
        mockSecurityContext("daniel@example.com");
        when(userRepository.findByEmail("daniel@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPassword")).thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserRequest request = UserRequest.builder()
                .name("Daniel Pontes")
                .password("newPassword")
                .build();

        User updated = userService.updateMe(request);

        assertNotNull(updated);
        assertEquals("Daniel Pontes", updated.getName());
        assertEquals("newEncodedPassword", updated.getPassword());
    }
}
