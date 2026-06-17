package com.taskflow.invite.dto;

import com.taskflow.invite.InviteStatus;
import com.taskflow.user.dto.UserResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InviteResponse {
    private UUID id;
    private UUID boardId;
    private String boardName;
    private UserResponse invitedBy;
    private String email;
    private String token;
    private InviteStatus status;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}
