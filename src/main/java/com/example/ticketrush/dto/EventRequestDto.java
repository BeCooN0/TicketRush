package com.example.ticketrush.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.Instant;

@Data
public class EventRequestDto {
    private String eventName;
    private String venue;
    private Instant startDate;
    private int totalRows;
    private int seatsPerRow;
    private BigDecimal basePrice;
}