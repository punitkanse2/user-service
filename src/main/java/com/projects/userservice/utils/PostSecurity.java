package com.projects.userservice.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.projects.userservice.dto.UserResponseDto;
import com.projects.userservice.entity.User;
import com.projects.userservice.services.UserService;

@Component
public class PostSecurity {

    private  final UserService userService;
    
    PostSecurity(UserService userService){
    	this.userService = userService;
    }
    
    public boolean isUser(Long userId) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        UserResponseDto c = userService.getUserById(userId);
        return c.userId().equals(user.getUserId());
    }

}
