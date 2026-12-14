package com.example.itjobportal.exception;

import lombok.Getter;


@Getter
public class InsufficientPointsException extends RuntimeException {

    private final int currentPoints;
    private final int requiredPoints;

    public InsufficientPointsException(int currentPoints, int requiredPoints) {
        super(String.format(
                "Số điểm hiện tại không đủ để mở khóa hồ sơ (cần %d điểm, hiện có %d điểm).",
                requiredPoints, currentPoints
        ));
        this.currentPoints = currentPoints;
        this.requiredPoints = requiredPoints;
    }
}
