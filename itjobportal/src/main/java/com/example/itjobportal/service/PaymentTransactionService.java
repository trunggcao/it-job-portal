package com.example.itjobportal.service;

import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.PaymentTransactionResponseDTO;
import com.example.itjobportal.entity.PaymentTransaction;
import com.example.itjobportal.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentTransactionService {
    private final PaymentTransactionRepository paymentTransactionRepository;

    private PaymentTransactionResponseDTO toDTO(PaymentTransaction paymentTransaction){
        return PaymentTransactionResponseDTO.builder()
                .id(paymentTransaction.getId())
                .stripeSessionId(paymentTransaction.getStripeSessionId())
                .packageName(paymentTransaction.getPackageName())
                .pointAwarded(paymentTransaction.getPointsAwarded())
                .amout(paymentTransaction.getAmount())
                .currency(paymentTransaction.getCurrency())
                .status(paymentTransaction.getStatus().toString())
                .createdAt(paymentTransaction.getCreatedAt())
                .userId(paymentTransaction.getUser().getId())
                .userFullName(paymentTransaction.getUser().getFullName())
                .userEmail(paymentTransaction.getUser().getEmail())
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<PaymentTransactionResponseDTO> getAllTransaction(int page, int size) {
        Pageable pageable = PageResponse.buildPageable(page, size);
        Page<PaymentTransaction> transactionPage = paymentTransactionRepository.findAllWithUser(pageable);
        return PageResponse.from(transactionPage.map(this::toDTO));
    }
}
