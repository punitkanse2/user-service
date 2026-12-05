package com.projects.userservice.controller;

import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.projects.userservice.clients.OrderServiceOpenFeignClient;
import com.projects.userservice.dto.LoginDto;
import com.projects.userservice.dto.LoginResponseDto;
import com.projects.userservice.dto.OrderRequestDto;
import com.projects.userservice.dto.UserRequestDto;
import com.projects.userservice.dto.UserResponseDto;
import com.projects.userservice.entity.User;
import com.projects.userservice.services.AuthService;
import com.projects.userservice.services.UserService;
import com.projects.userservice.servicesImpl.UserServiceImpl;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/userservice")
@RefreshScope
public class UserServiceController {

	private final UserService userService;

	private final AuthService authService;
	
	private final OrderServiceOpenFeignClient orderServiceOpenFeignClient;

	UserServiceController(UserService userService, AuthService authService, OrderServiceOpenFeignClient orderServiceOpenFeignClient) {
		this.userService = userService;
		this.authService = authService;
		this.orderServiceOpenFeignClient = orderServiceOpenFeignClient;
	}

	Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
	
	@Value("${deploy.env}")
	private String deployEnv;

	/*
	 * //Exception Handling for UserId
	 * 
	 * @ExceptionHandler(NoSuchElementException.class) public ResponseEntity<String>
	 * handleNoSuchElementException(NoSuchElementException e) { return
	 * ResponseEntity.status(404).body("User not found: " + e.getMessage()); }
	 */

	// SignUp for new user
	@PostMapping("/signup")
	public ResponseEntity<UserResponseDto> addUser(@RequestBody @Valid UserRequestDto user) {
		UserResponseDto toCreateUser = userService.addUser(user);
		return ResponseEntity.ok(toCreateUser);
	}

	// Login for existing user
	@PostMapping("/login")
	public ResponseEntity<LoginResponseDto> login(@RequestBody LoginDto loginDto, HttpServletRequest request,
			HttpServletResponse response) {
		LoginResponseDto loginResponseDto = authService.login(loginDto);

		Cookie cookie = new Cookie("refreshToken", loginResponseDto.getRefreshToken());
		cookie.setHttpOnly(true);
		cookie.setSecure("production".equals(deployEnv));
		response.addCookie(cookie);

		return ResponseEntity.ok(loginResponseDto);
	}

	// Refresh new token
	@PostMapping("/refresh")
	public ResponseEntity<LoginResponseDto> refresh(HttpServletRequest request) {
		String refreshToken = Arrays.stream(request.getCookies())
				.filter(cookie -> "refreshToken".equals(cookie.getName())).findFirst().map(Cookie::getValue)
				.orElseThrow(() -> new AuthenticationServiceException("Refresh token not found inside the Cookies"));
		LoginResponseDto loginResponseDto = authService.refreshToken(refreshToken);

		return ResponseEntity.ok(loginResponseDto);
	}

	// CRUD Operations for UserId
	@Secured({"ROLE_USER", "ROLE_ADMIN"})
	@GetMapping("/{userId}")
	public ResponseEntity<UserResponseDto> getUserById(@PathVariable long userId) {
		UserResponseDto user = userService.getUserById(userId);
		return ResponseEntity.ok(user);
	}

	@GetMapping("/users")
	public ResponseEntity<List<User>> getAllUsers() {
		List<User> users = userService.getAllUsers();
		return ResponseEntity.ok(users);
	}
	
	@GetMapping("/hello")
	public String getHello() {
		return orderServiceOpenFeignClient.helloOrders(); 
	}
	 
	@GetMapping("/order/{orderId}")
	public ResponseEntity<OrderRequestDto> getOrderById(@PathVariable Long orderId) {
		return orderServiceOpenFeignClient.getOrderById(orderId);
	}
	

	@PutMapping("/usersUpdate")
	public ResponseEntity<User> updateUser(@RequestBody @Valid User user) {
		userService.updateUser(user);
		return ResponseEntity.ok(user);
	}

	@DeleteMapping("/deleteAccount/{userId}")
	public ResponseEntity<String> deleteUser(@PathVariable Long userId) {
		String act = userService.deleteUser(userId);
		return ResponseEntity.ok(act);
	}

}
