package com.taskflow.invite;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InviteRepository extends JpaRepository<BoardInvite, UUID> {
    Optional<BoardInvite> findByToken(String token);
    List<BoardInvite> findByBoardIdAndStatus(UUID boardId, InviteStatus status);
    Optional<BoardInvite> findByBoardIdAndEmailAndStatus(UUID boardId, String email, InviteStatus status);
}
