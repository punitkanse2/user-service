package com.projects.userservice.dto;

import java.time.Instant;

import lombok.Data;

@Data
public class ApiResponse<T> {
	private Instant timestamp;
	private T users;
	private String error;
	
	
	public ApiResponse() {
		this.timestamp = Instant.now();
	}

	public ApiResponse(T users) {
		this();
		this.users = users;
	}
	
}
