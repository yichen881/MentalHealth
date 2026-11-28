package com.example.mentalhealth.repository;

import com.example.mentalhealth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    // 根据角色查询用户列表
    List<User> findByRole(String role);
}