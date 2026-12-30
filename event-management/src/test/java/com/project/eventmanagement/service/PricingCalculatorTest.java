package com.project.eventmanagement.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingCalculatorTest {

    private final BigDecimal price = new BigDecimal("1000");
    private final LocalDateTime start = LocalDateTime.of(2027, 1, 10, 10, 0);

    @Test
    void shortEventCostsOneDay() {
        assertEquals(0, new BigDecimal("1000").compareTo(PricingCalculator.venueCost(price, start, start.plusHours(6))));
    }

    @Test
    void exactlyOneDayCostsOneDay() {
        assertEquals(0, new BigDecimal("1000").compareTo(PricingCalculator.venueCost(price, start, start.plusHours(24))));
    }

    @Test
    void startedSecondDayIsCharged() {
        assertEquals(0, new BigDecimal("2000").compareTo(PricingCalculator.venueCost(price, start, start.plusHours(25))));
    }

    @Test
    void threeDays() {
        assertEquals(0, new BigDecimal("3000").compareTo(PricingCalculator.venueCost(price, start, start.plusDays(3))));
    }
}
