package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select user from User user where user.userID = :id")
    Optional<User> findByIdForUpdate(@Param("id") Long id);

    User findByUsername(String username);

    User findByUserPhone(String userPhone);

    Optional<Object> findByUsernameAndUserPhone(String username, String userPhone);
}
