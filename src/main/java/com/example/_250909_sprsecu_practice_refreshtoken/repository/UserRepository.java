package com.example._250909_sprsecu_practice_refreshtoken.repository;

import com.example._250909_sprsecu_practice_refreshtoken.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
