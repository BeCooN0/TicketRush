package com.example.ticketrush.repository;

import com.example.ticketrush.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {

}
