package com.shubhangi.inventorymanagement.repository;

import com.shubhangi.inventorymanagement.entity.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>{

  @Query("""
        SELECT u FROM User u
        LEFT JOIN FETCH u.roles
        WHERE u.email = :email
        """)
Optional<User> findByEmail(@Param("email") String email);

    boolean existsByEmail(String email);
}

