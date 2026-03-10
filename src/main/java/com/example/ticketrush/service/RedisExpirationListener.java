package com.example.ticketrush.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class RedisExpirationListener extends KeyExpirationEventMessageListener {

    private final SimpMessagingTemplate simpMessagingTemplate;
    private static final String SEAT_LOCK_PREFIX = "seat:lock:";
    public RedisExpirationListener(RedisMessageListenerContainer listenerContainer, SimpMessagingTemplate simpMessagingTemplate) {
        super(listenerContainer);
        this.simpMessagingTemplate = simpMessagingTemplate;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String expiredKey = message.toString();

        if (expiredKey.startsWith(SEAT_LOCK_PREFIX)) {
            String seatIdStr = expiredKey.replace(SEAT_LOCK_PREFIX, "");
            try {
                Long seatId = Long.parseLong(seatIdStr);
                log.info("10 წუთი გავიდა! ლოკი მოიხსნა ადგილისთვის: {}. ვაბრუნებთ AVAILABLE სტატუსზე.", seatId);

                broadcastSeatUpdate(seatId, "AVAILABLE");
            } catch (NumberFormatException e) {
                log.error("ვერ მოხერხდა seatId-ის ამოღება გასაღებიდან: {}", expiredKey);
            }
        }
    }

    private void broadcastSeatUpdate(Long seatId, String status) {
        String payload = String.format("{\"seatId\": %d, \"status\": \"%s\"}", seatId, status);
        simpMessagingTemplate.convertAndSend("/topic/seats", payload);
    }
}