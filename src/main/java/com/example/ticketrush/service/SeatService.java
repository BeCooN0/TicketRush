package com.example.ticketrush.service;

import com.example.ticketrush.config.SeatConfiguration;
import com.example.ticketrush.entity.Event;
import com.example.ticketrush.entity.enums.SeatStatus;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class SeatService {

    private final JdbcTemplate jdbcTemplate;

    public void addSeat(SeatConfiguration seatConfiguration, Event event) {

        List<Object[]> batchArgs = new ArrayList<>();

        for (int i = 0; i < seatConfiguration.getRegularRows(); i++) {
            for (int j = 1; j <= seatConfiguration.getSeatPerRegularRow(); j++) {
                batchArgs.add(new Object[]{
                        "REG-" + i + "_" + j,
                        seatConfiguration.getRegularRowPrice(),
                        SeatStatus.AVAILABLE.name(),
                        event.getId(),
                        0L
                });
            }
        }

        for (int i = 0; i < seatConfiguration.getVipRows(); i++) {
            for (int j = 1; j <= seatConfiguration.getSeatsPerVipRow(); j++) {
                batchArgs.add(new Object[]{
                        "VIP-" + i + "_" + j,
                        seatConfiguration.getVipRowPrice(),
                        SeatStatus.AVAILABLE.name(),
                        event.getId(),
                        0L
                });
            }
        }

        String sql = "INSERT INTO seat (seat_number, price, status, event_id, version) VALUES(?,?,?,?,?)";
        jdbcTemplate.batchUpdate(sql, batchArgs);

        log.info("წარმატებით დაემატა {} ადგილი ღონისძიებისთვის: {}", batchArgs.size(), event.getId());
    }
}