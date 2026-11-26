package com.projects.userservice.servicesImpl;

import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.projects.userservice.dto.OrderRequestDto;
import com.projects.userservice.dto.UserRequestDto;
import com.projects.userservice.dto.UserResponseDto;
import com.projects.userservice.entity.User;
import com.projects.userservice.mapper.UserMapper;
import com.projects.userservice.repository.UserRepository;
import com.projects.userservice.services.UserService;

@Service
public class UserServiceImpl implements UserService, UserDetailsService {
	
	private final UserRepository repository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    
    private final String CACHE_NAME = "users";
    
    UserServiceImpl(UserRepository repository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
		this.repository = repository;
		this.userMapper = userMapper;
		this.passwordEncoder = passwordEncoder;
	}
    
    
	Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
	
	
	//CRUD Operation Services for UserId
	
	//Find User by ID
	@Cacheable(cacheNames = CACHE_NAME, key = "#userId")
	public UserResponseDto getUserById(Long userId){
		if (!repository.existsById(userId)) {
			log.error("User not found with id: {}", userId);
			throw new NoSuchElementException("User not found with id: " + userId);
		}
		else {
			User user = repository.findById(userId).orElseThrow(() -> new NoSuchElementException("User not found with id: " + userId));
			log.info("User found with id: {}", userId);
			return userMapper.toUserResponseDto(user);
		}
	}
	
	
	//Create User
	@Override
	@CachePut(cacheNames = CACHE_NAME, key = "#result.id")
	public UserResponseDto addUser(UserRequestDto user){
		Optional<User> existingUser = repository.findByEmail(user.email());
		if (existingUser.isPresent()) {
			log.error("User already exists with email: {}", user.email());
			throw new IllegalArgumentException("User already exists with email: " + user.email());
		}
		else {
			log.info("Creating new user with email: {}", user.email());
			User userEntity = userMapper.toUser(user);
			userEntity.setPassword(passwordEncoder.encode(user.password()));
			return userMapper.toUserResponseDto(repository.save(userEntity));
		}
	}

	
	//Update User
	@Override
	@CachePut(cacheNames = CACHE_NAME, key = "#result.id")
	public Optional<User> updateUser(User user) {
		Optional<User> existingUser = repository.findById(user.getUserId());
		if (existingUser.isPresent()) {
			User updatedUser = existingUser.get();
			updatedUser.setAddress(user.getAddress());
			updatedUser.setName(user.getName());
			log.info("Updating user with id: {}", updatedUser.getUserId());
			return Optional.of(repository.save(updatedUser));
		} else {
			log.error("User not found with id: {}", user.getUserId());
			throw new NoSuchElementException("User not found with given id");
		}
	}
	
	
	//Delete User
	@Override
	public String deleteUser(Long id) {
		if (!repository.existsById(id)) {
			log.error("User not found with id: {}", id);
			throw new NoSuchElementException("User not found with id: " + id);
		}
		else {
			repository.deleteById(id);
			log.info("User deleted with id: {}", id);
			return "User deleted successfully";
		}
	}
	
	
	//Get All Users
	@Cacheable(cacheNames = "addUser", key = "#result.id")
	public List<User> getAllUsers() {
		return repository.findAll();
	}
	
	
	
	
	// Implementing UserDetailsService interface method
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// TODO Auto-generated method stub
		return repository.findByEmail(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
	}
	
}
