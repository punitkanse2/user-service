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
	
	public Instant getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Instant timestamp) {
		this.timestamp = timestamp;
	}

	public T getUsers() {
		return users;
	}

	public void setUsers(T users) {
		this.users = users;
	}
	
	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}
	
}
