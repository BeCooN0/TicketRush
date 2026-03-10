package com.example.ticketrush.service;

import com.example.ticketrush.entity.Order;
import com.example.ticketrush.entity.Seat;
import com.example.ticketrush.entity.enums.OrderStatus;
import com.example.ticketrush.entity.enums.SeatStatus;
import com.example.ticketrush.repository.OrderRepository;
import com.example.ticketrush.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final OrderRepository orderRepository;
    private final SeatRepository seatRepository;
    private final ObjectMapper objectMapper;
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final StringRedisTemplate redisTemplate;

    private static final String SEAT_LOCK_PREFIX = "seat:lock:";

    @KafkaListener(topics = "topic_order")
    @Transactional
    public void paymentEventConsumer(ConsumerRecord<String, String> record) {
        try {
            Order orderPayload = objectMapper.readValue(record.value(), Order.class);
            Long orderId = orderPayload.getId();
            Long seatId = orderPayload.getSeat().getId();

            log.info("მუშავდება გადახდა შეკვეთისთვის: {}", orderId);

            Order order = orderRepository.findById(orderId).orElseThrow();
            order.setOrderStatus(OrderStatus.COMPLETED);
            orderRepository.save(order);

            Seat seat = seatRepository.findById(seatId).orElseThrow();
            seat.setStatus(SeatStatus.SOLD);
            seatRepository.save(seat);

            redisTemplate.delete(SEAT_LOCK_PREFIX + seatId);
            broadcastSeatUpdate(seatId, "SOLD");

            sendWebSocketNotification(order.getUserId(), "Your order " + orderId + " დადასტურებულია!");

        } catch (Exception e) {
            log.error("შეცდომა კაფკა მესიჯის დამუშავებისას", e);
        }
    }

    private void broadcastSeatUpdate(Long seatId, String status) {
        String message = String.format("{\"seatId\": %d, \"status\": \"%s\"}", seatId, status);
        simpMessagingTemplate.convertAndSend("/topic/seats", message);
    }

    private void sendWebSocketNotification(Long userId, String message) {
        simpMessagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notification",
                message
        );
    }
}