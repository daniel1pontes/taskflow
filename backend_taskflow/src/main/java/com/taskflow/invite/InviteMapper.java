package com.taskflow.invite;

import com.taskflow.invite.dto.InviteResponse;
import com.taskflow.user.UserMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface InviteMapper {
    InviteMapper INSTANCE = Mappers.getMapper(InviteMapper.class);

    @Mapping(source = "board.id", target = "boardId")
    @Mapping(source = "board.name", target = "boardName")
    InviteResponse toResponse(BoardInvite invite);

    List<InviteResponse> toResponseList(List<BoardInvite> invites);
}
