package com.example.itjobportal.repository;

import com.example.itjobportal.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByActivationToken(String activationToken);

    @Query("SELECT u FROM User u WHERE :keyword IS NULL " +
            "OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<User> getUserByNameOrEmail(@Param("keyword") String keyword, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE User u SET u.points = COALESCE(u.points, 0) - :cost " +
            "WHERE u.id = :employerId AND COALESCE(u.points, 0) >= :cost")
    int deductPointsIfEnough(@Param("employerId") Long employerId, @Param("cost") int cost);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE User u SET u.points = COALESCE(u.points, 0) + :amount " +
            "WHERE u.id = :employerId AND :amount > 0")
    int addPoints(@Param("employerId") Long employerId, @Param("amount") int amount);
}
