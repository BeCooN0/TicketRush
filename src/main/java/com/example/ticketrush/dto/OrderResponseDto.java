package com.example.ticketrush.dto;

import com.example.ticketrush.entity.enums.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class OrderResponseDto {
    private Long id;
    private Instant createdAt;
    private BigDecimal totalPrice;
    private Long userId;
    private Long eventId;
    private OrderStatus orderStatus;
    private Long seatId;
}
