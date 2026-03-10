package com.example.ticketrush.service;

import com.example.ticketrush.dto.EventRequestDto;
import com.example.ticketrush.dto.EventResponseDto;
import com.example.ticketrush.entity.Event;
import com.example.ticketrush.entity.Seat;
import com.example.ticketrush.entity.enums.SeatType;
import com.example.ticketrush.mapping.EventMapper;
import com.example.ticketrush.repository.EventRepository;
import com.example.ticketrush.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;
    private final EventMapper eventMapper;

    public EventResponseDto createEvent(EventRequestDto dto) {
        List<Seat> seats = new ArrayList<>();
        Event event = new Event();
        event.setEventName(dto.getEventName());
        event.setVenue(dto.getVenue());
        event.setStartDate(Instant.now());
        int totalRows = dto.getTotalRows();
        int seatsPerRow = dto.getSeatsPerRow();

        for (int row = 1; row < totalRows; row++) {
            for (int number  = 1; number < seatsPerRow; number++) {
                Seat seat = new Seat();
                seat.setSeatNumber(String.valueOf(number));
                seat.setRowNumber(row);
                if (row < 3){
                    seat.setSeatType(SeatType.PREMIUM);
                    seat.setPrice(dto.getBasePrice().multiply(BigDecimal.valueOf(2)));
                }
                else {
                    seat.setPrice(dto.getBasePrice());
                    seat.setSeatType(SeatType.CHEAP);
                }

                seats.add(seat);
            }
        }

        seatRepository.saveAll(seats);

        return eventMapper.toDto(event);
    }
}
