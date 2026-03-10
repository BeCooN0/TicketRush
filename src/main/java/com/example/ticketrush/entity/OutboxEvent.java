package com.example.ticketrush.entity;

import lombok.Data;

@Data
public class OutboxEvent {
    private Long id;
    private String aggregateType;
    private String aggregateId;
    private boolean process;
    private String type;
    private String payload;
}
