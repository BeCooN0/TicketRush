package com.example.ticketrush.service;

import com.example.ticketrush.entity.OutboxEvent;
import com.example.ticketrush.repository.OutBoxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutBoxEventProducer {

    @Value("${topicName:topic_order}")
    private String topicName;

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final OutBoxRepository outBoxRepository;

    @Transactional
    @Scheduled(fixedDelay = 500)
    public void publishOutboxEvent() {
        List<OutboxEvent> pendingEvents = outBoxRepository.findAllProcessIsFalse();

        for (OutboxEvent event : pendingEvents) {
            try {
                kafkaTemplate.send(topicName, event.getAggregateId(), event.getPayload());

                event.setProcess(true);
                outBoxRepository.save(event);

                log.info("OutBox Event {} წარმატებით გაიგზავნა Kafka-ში", event.getId());
            } catch (Exception e) {
                log.error("ვერ მოხერხდა Event-ის გაგზავნა: {}", event.getId(), e);
            }
        }
    }
}