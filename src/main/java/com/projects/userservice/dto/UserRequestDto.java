package com.projects.userservice.dto;

import java.time.Instant;
import java.util.Set;

import com.projects.userservice.entity.enums.Role;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public record UserRequestDto(
		@NotBlank(message = "Name is mandatory")
		String name,
		
		@NotBlank(message = "Email is mandatory")
		@Email(message = "Email should be valid")
		String email,
		
		String password,
		
		String address,
		
		Instant createdAt,
		
		Set<Role> roles
		
		) {
}