package com.stockprediction.service;

import com.stockprediction.dto.MarketStatus;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Service
public class MarketStatusService {

    private static final LocalTime OPEN = LocalTime.of(9, 30);
    private static final LocalTime CLOSE = LocalTime.of(16, 0);

    public MarketStatus getStatus() {
        LocalTime now = LocalTime.now();
        boolean open = !now.isBefore(OPEN) && now.isBefore(CLOSE);
        String status = open ? "Open" : "Closed";
        String nextOpen = "9:30 AM ET";
        String nextClose = "4:00 PM ET";
        String message = open ? "Market closes at " + nextClose : "Market opens at " + nextOpen + " tomorrow";
        return new MarketStatus(open, status, nextOpen, nextClose, message);
    }
}
