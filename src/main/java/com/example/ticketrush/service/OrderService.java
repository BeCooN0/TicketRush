package com.example.ticketrush.service;

import com.example.ticketrush.dto.OrderRequestDto;
import com.example.ticketrush.dto.OrderResponseDto;
import com.example.ticketrush.entity.*;
import com.example.ticketrush.entity.enums.OrderStatus;
import com.example.ticketrush.repository.OrderAuditRepository;
import com.example.ticketrush.mapping.OrderMapper;
import com.example.ticketrush.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final SeatRepository seatRepository;
    private final OrderMapper orderMapper;
    private final OrderAuditRepository orderAuditRepository;
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final ObjectMapper objectMapper;
    private final OutBoxRepository outBoxRepository;
    private final StringRedisTemplate redisTemplate;

    private static final String SEAT_LOCK_PREFIX = "seat:lock:";

    public boolean holdSeat(Long seatId, Long userId) {
        String lockKey = SEAT_LOCK_PREFIX + seatId;
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, String.valueOf(userId), Duration.ofMinutes(10));

        if (Boolean.TRUE.equals(acquired)) {
            log.info("ადგილი {} დროებით დაჯავშნა მომხმარებელმა {}", seatId, userId);
            broadcastSeatUpdate(seatId, "RESERVED");
            return true;
        }

        log.warn("ადგილი {} უკვე დაკავებულია სხვა მომხმარებლის მიერ", seatId);
        return false;
    }

    @Transactional
    public OrderResponseDto processOrder(OrderRequestDto request, Long userId) {

        Long seatId = request.getSeatId();
        String lockKey = SEAT_LOCK_PREFIX + seatId;

        String lockedByUserId = redisTemplate.opsForValue().get(lockKey);
        if (lockedByUserId == null || !lockedByUserId.equals(String.valueOf(userId))) {
            throw new RuntimeException("ადგილი არ არის დაჯავშნილი თქვენს მიერ ან 10-წუთიანი დრო ამოიწურა!");
        }

        Seat seat = seatRepository.findById(seatId).orElseThrow(() -> new RuntimeException("სკამი არ არსებობს"));

        Order order = new Order();
        order.setSeat(seat);
        order.setUserId(userId);
        order.setPrice(seat.getPrice());
        order.setOrderStatus(OrderStatus.PROCESSING);

        Order savedOrder = orderRepository.save(order);

        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setType("ORDER_PAYMENT_REQUESTED");
        outboxEvent.setAggregateType("ORDER");
        outboxEvent.setId(UUID.randomUUID().node());
        outboxEvent.setAggregateId(savedOrder.getId().toString());

        try {
            outboxEvent.setPayload(objectMapper.writeValueAsString(savedOrder));
        } catch (Exception e) {
            log.error("JSON სერიალიზაციის ერორი", e);
            throw new RuntimeException("სისტემური შეცდომა გადახდის პროცესში");
        }

        outBoxRepository.save(outboxEvent);
        audit(savedOrder);

        return orderMapper.toDto(savedOrder);
    }

    private void audit(Order order) {
        OrderAudit orderAudit = new OrderAudit();
        orderAudit.setOrderStatus(order.getOrderStatus());
        orderAudit.setOrderId(order.getId());
        orderAudit.setCreatedAt(Instant.now());
        orderAuditRepository.save(orderAudit);
    }

    public void broadcastSeatUpdate(Long seatId, String status) {
        String message = String.format("{\"seatId\": %d, \"status\": \"%s\"}", seatId, status);
        simpMessagingTemplate.convertAndSend("/topic/seats", message);
    }
}