package com.example.itjobportal.repository;

import com.example.itjobportal.entity.PaymentTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction , Long> {
    boolean existsByStripeSessionId(String stripeSessionId);
    List<PaymentTransaction> findByUserId(Long userId);

    @Query(
            value = "SELECT pt FROM PaymentTransaction pt JOIN FETCH pt.user",
            countQuery = "SELECT COUNT(pt) FROM PaymentTransaction pt"
    )
    Page<PaymentTransaction> findAllWithUser(Pageable pageable);
}
