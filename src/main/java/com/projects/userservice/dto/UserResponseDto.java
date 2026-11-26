package com.projects.userservice.dto;

import java.time.Instant;
import java.util.Set;

import com.projects.userservice.entity.enums.Role;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.FetchType;

public record UserResponseDto(
		Long userId,
		String name,
		String email,
		/*
		 * Set<Role> roles, Set<String> permissions,
		 */
		String address,
		Instant createdAt,
		Set<Role> roles
		) {
}