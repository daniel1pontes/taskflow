package com.taskflow.user;

import com.taskflow.user.dto.UserRequest;
import com.taskflow.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Endpoints para gerenciamento do perfil do usuário logado")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping("/me")
    @Operation(summary = "Obter perfil do usuário logado")
    public ResponseEntity<UserResponse> getMe() {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(userMapper.toResponse(user));
    }

    @PutMapping("/me")
    @Operation(summary = "Atualizar nome ou senha do usuário logado")
    public ResponseEntity<UserResponse> updateMe(@Valid @RequestBody UserRequest request) {
        User updated = userService.updateMe(request);
        return ResponseEntity.ok(userMapper.toResponse(updated));
    }

    @DeleteMapping("/me")
    @Operation(summary = "Excluir conta do usuário logado")
    public ResponseEntity<Void> deleteMe() {
        userService.deleteMe();
        return ResponseEntity.noContent().build();
    }
}
