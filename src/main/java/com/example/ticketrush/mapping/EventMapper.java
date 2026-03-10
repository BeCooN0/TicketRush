package com.example.ticketrush.mapping;

import com.example.ticketrush.dto.EventRequestDto;
import com.example.ticketrush.dto.EventResponseDto;
import com.example.ticketrush.entity.Event;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "string")
public interface EventMapper {
    EventResponseDto toDto(Event event);
    Event toEvent(EventRequestDto dto);
    Event toUpdate(EventRequestDto dto, @MappingTarget Event event);
}
