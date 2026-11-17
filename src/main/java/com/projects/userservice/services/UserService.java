package com.projects.userservice.services;

import java.util.*;

import org.springframework.stereotype.Service;

import com.projects.userservice.dto.UserRequestDto;
import com.projects.userservice.dto.UserResponseDto;
import com.projects.userservice.entity.User;

import lombok.RequiredArgsConstructor;

public interface UserService {
	
	UserResponseDto getUserById(Long id);
	UserResponseDto addUser(UserRequestDto user);
	Optional<User> updateUser(User user);
	String deleteUser(Long id);
	List<User> getAllUsers();
	
}
