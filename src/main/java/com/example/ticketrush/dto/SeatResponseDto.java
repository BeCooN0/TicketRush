package com.example.ticketrush.dto;

import com.example.ticketrush.entity.enums.SeatStatus;
import com.example.ticketrush.entity.enums.SeatType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class SeatResponseDto {
    private Long id;
    private String seatNumber;
    private Instant createdAt;
    private BigDecimal price;
    private SeatStatus seatStatus;
    private SeatType seatType;
}
