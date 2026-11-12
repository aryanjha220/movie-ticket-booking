package com.example.demo.scheduler;

import com.example.demo.service.HoldExpiryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SeatExpirationScheduler {
    private static final Logger log = LoggerFactory.getLogger(SeatExpirationScheduler.class);
    private final HoldExpiryService expiry;

    public SeatExpirationScheduler(HoldExpiryService expiry) { this.expiry = expiry; }

    @Scheduled(fixedDelay = 30_000)
    public void releaseExpiredHolds() {
        int released = expiry.expireStaleHolds();
        if (released > 0) log.info("Released {} expired seat holds", released);
    }
}