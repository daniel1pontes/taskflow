package com.taskflow.invite.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcceptDeclineRequest {

    @NotBlank(message = "O token do convite é obrigatório")
    private String token;
}
