package com.taskflow.user;

import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.user.dto.UserRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário logado não encontrado no banco de dados."));
    }

    @Transactional
    public User updateMe(UserRequest request) {
        User currentUser = getCurrentUser();

        if (request.getName() != null && !request.getName().isBlank()) {
            currentUser.setName(request.getName());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            currentUser.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return userRepository.save(currentUser);
    }

    @Transactional
    public void deleteMe() {
        User currentUser = getCurrentUser();
        userRepository.delete(currentUser);
        SecurityContextHolder.clearContext();
    }
}
