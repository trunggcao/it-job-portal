package com.example.itjobportal.exception;

import lombok.Getter;


@Getter
public class InsufficientPointsException extends RuntimeException {

    private final int currentPoints;
    private final int requiredPoints;

    public InsufficientPointsException(int currentPoints, int requiredPoints) {
        this(
                currentPoints,
                requiredPoints,
                String.format(
                        "Số điểm hiện tại không đủ để mở khóa hồ sơ (cần %d điểm, hiện có %d điểm).",
                        requiredPoints, currentPoints
                )
        );
    }

    public InsufficientPointsException(int currentPoints, int requiredPoints, String message) {
        super(message);
        this.currentPoints = currentPoints;
        this.requiredPoints = requiredPoints;
    }
}
