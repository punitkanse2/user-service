package com.projects.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.projects.userservice.entity.Session;
import com.projects.userservice.entity.User;

import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {
    List<Session> findByUser(User user);

    Optional<Session> findByRefreshToken(String refreshToken);
}
