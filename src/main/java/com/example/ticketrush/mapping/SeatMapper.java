package com.example.ticketrush.mapping;

import com.example.ticketrush.config.SeatConfiguration;
import com.example.ticketrush.dto.SeatResponseDto;
import com.example.ticketrush.entity.Seat;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SeatMapper {
    Seat toSeat(SeatConfiguration dto);
    Seat toUpdate(SeatConfiguration configuration, @MappingTarget Seat seat);
    SeatResponseDto toDto(SeatConfiguration seat);
}
