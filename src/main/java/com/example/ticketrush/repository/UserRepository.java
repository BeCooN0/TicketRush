package com.example.ticketrush.repository;

import com.example.ticketrush.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
