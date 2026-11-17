package com.projects.userservice.services;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.projects.userservice.dto.LoginDto;
import com.projects.userservice.dto.LoginResponseDto;
import com.projects.userservice.entity.User;
import com.projects.userservice.mapper.UserMapper;
import com.projects.userservice.servicesImpl.JwtService;
/*import com.projects.userservice.servicesImpl.SessionService;*/

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
	private final SessionService sessionService;
    private final UserMapper userMapper;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService, UserService userService,
			SessionService sessionService, UserMapper userMapper) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.userService = userService;
		this.sessionService = sessionService;
		this.userMapper = userMapper;
	}

	public LoginResponseDto login(LoginDto loginDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword())
        );

        User user = (User) authentication.getPrincipal();
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
		/* sessionService.generateNewSession(user, refreshToken); */

        return new LoginResponseDto(user.getUserId(), accessToken, refreshToken);
    }

    public LoginResponseDto refreshToken(String refreshToken) {
        Long userId = jwtService.getUserIdFromToken(refreshToken);
		/* sessionService.validateSession(refreshToken); */
        User user = userMapper.toUser(userService.getUserById(userId));

        String accessToken = jwtService.generateAccessToken(user);
        return new LoginResponseDto(user.getUserId(), accessToken, refreshToken);
    }
}
