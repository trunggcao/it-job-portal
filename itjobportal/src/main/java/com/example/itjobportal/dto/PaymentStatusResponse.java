package com.example.itjobportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentStatusResponse {
    private String sessionId;
    private String status;
    private String message;
    private String packageName;
    private Integer pointsAwarded;
    private BigDecimal amount;
    private String currency;
    private Integer currentPoints;
    private LocalDateTime createdAt;
}
