package com.sergio.fullstack.backend.repositories;

import com.sergio.fullstack.backend.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {}
