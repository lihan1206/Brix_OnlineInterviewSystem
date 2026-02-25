package com.interview.repository;

import com.interview.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    
    @Query("SELECT u FROM User u WHERE u.username = :input OR u.email = :input OR u.phone = :input")
    Optional<User> findByUsernameOrEmailOrPhone(@Param("input") String input);
    
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);
    Boolean existsByPhone(String phone);
    
    java.util.List<User> findByRole(User.Role role);
}
