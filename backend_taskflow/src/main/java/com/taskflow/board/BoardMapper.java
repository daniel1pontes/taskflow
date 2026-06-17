package com.taskflow.board;

import com.taskflow.board.dto.BoardMemberResponse;
import com.taskflow.board.dto.BoardResponse;
import com.taskflow.user.UserMapper;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface BoardMapper {
    BoardMapper INSTANCE = Mappers.getMapper(BoardMapper.class);

    BoardResponse toResponse(Board board);

    List<BoardResponse> toResponseList(List<Board> boards);

    BoardMemberResponse toMemberResponse(BoardMember member);

    List<BoardMemberResponse> toMemberResponseList(List<BoardMember> members);
}
