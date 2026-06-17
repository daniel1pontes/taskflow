package com.taskflow.invite.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InviteRequest {

    @NotBlank(message = "O e-mail do convidado é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    private String email;
}
