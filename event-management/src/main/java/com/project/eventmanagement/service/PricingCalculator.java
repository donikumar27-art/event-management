package com.project.eventmanagement.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

public final class PricingCalculator {
    private PricingCalculator() {}

    /** Venues are charged per started day (minimum one day). */
    public static BigDecimal venueCost(BigDecimal pricePerDay, LocalDateTime start, LocalDateTime end) {
        long minutes = Duration.between(start, end).toMinutes();
        long days = Math.max(1, (minutes + 1439) / 1440);
        return pricePerDay.multiply(BigDecimal.valueOf(days));
    }
}
