package com.taskflow.board.dto;

import com.taskflow.board.BoardRole;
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
public class BoardMemberResponse {
    private UUID id;
    private UserResponse user;
    private BoardRole role;
    private LocalDateTime joinedAt;
}
