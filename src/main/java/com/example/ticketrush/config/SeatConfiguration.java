package com.example.ticketrush.config;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class SeatConfiguration {
    private int vipRows;
    private int regularRows;
    private int seatsPerVipRow;
    private BigDecimal vipRowPrice;
    private int seatPerRegularRow;
    private BigDecimal regularRowPrice;

}
