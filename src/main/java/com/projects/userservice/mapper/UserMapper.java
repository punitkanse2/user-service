package com.projects.userservice.mapper;

import org.mapstruct.Mapper;

import com.projects.userservice.dto.UserRequestDto;
import com.projects.userservice.dto.UserResponseDto;
import com.projects.userservice.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
	
	UserResponseDto toUserResponseDto(User user);
	User toUser(UserResponseDto userResponseDto);
	UserRequestDto toUserRequestDto(User user);
	User toUser(UserRequestDto userRequestDto);
	
}
