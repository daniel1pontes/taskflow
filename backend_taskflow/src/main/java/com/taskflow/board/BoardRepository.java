package com.taskflow.board;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BoardRepository extends JpaRepository<Board, UUID> {

    @Query("SELECT DISTINCT b FROM Board b LEFT JOIN BoardMember bm ON bm.board.id = b.id WHERE b.owner.id = :userId OR bm.user.id = :userId")
    List<Board> findAllByOwnerOrMember(@Param("userId") UUID userId);
}
