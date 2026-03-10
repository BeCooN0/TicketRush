package com.example.ticketrush.mapping;
import com.example.ticketrush.dto.OrderRequestDto;
import com.example.ticketrush.dto.OrderResponseDto;
import com.example.ticketrush.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderResponseDto toDto(Order order);
    Order toUpdate(OrderRequestDto dto, @MappingTarget Order order);
    Order toOrder(OrderRequestDto dto);
}
