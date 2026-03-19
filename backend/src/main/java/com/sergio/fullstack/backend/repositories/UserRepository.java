package com.sergio.fullstack.backend.repositories;

import com.sergio.fullstack.backend.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT u.id as id, u.name as name, u.email as email FROM User u WHERE u.id = :id")
    UserProjection findProjectedById(@Param("id") Long id);
}
