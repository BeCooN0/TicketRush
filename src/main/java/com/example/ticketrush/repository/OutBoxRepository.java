package com.example.ticketrush.repository;

import com.example.ticketrush.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutBoxRepository extends JpaRepository<OutboxEvent, Long> {
    List<OutboxEvent> findAllProcessIsFalse();
}
