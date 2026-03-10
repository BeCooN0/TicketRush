package com.example.ticketrush.repository;

import com.example.ticketrush.entity.Seat;
import com.example.ticketrush.entity.enums.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    Optional<Seat> findByIdAndStatusAvailable(Long seatId);
    Optional<Seat> findSeatIdWithLockType(Long id);
    List<Seat> findAllSeatIdAndStatusIsAvailable(Long id);
}
