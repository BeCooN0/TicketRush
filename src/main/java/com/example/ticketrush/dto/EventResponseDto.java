package com.example.ticketrush.dto;

import com.example.ticketrush.entity.Seat;
import lombok.Data;
import java.time.Instant;
import java.util.List;

@Data
public class EventResponseDto {
    private Long id;
    private String eventName;
    private Instant createdAt;
    private List<Seat> seatsIds;
    private String venue;
    private Long rows;
    private Long seatsPerRow;
}
