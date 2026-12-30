package com.project.eventmanagement.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "events")
@Getter @Setter
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String eventType;

    @Column(length = 1000)
    private String description;

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id")
    private User client;

    @ManyToOne
    @JoinColumn(name = "organizer_id")
    private User organizer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "venue_id")
    private Venue venue;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int expectedGuests;

    private String status = "REQUESTED";        // REQUESTED, CONFIRMED, COMPLETED, CANCELLED
    private String paymentStatus = "UNPAID";    // UNPAID, PAID

    @Column(precision = 14, scale = 2)
    private BigDecimal venueCost = BigDecimal.ZERO;
    @Column(precision = 14, scale = 2)
    private BigDecimal cateringCost = BigDecimal.ZERO;
    @Column(precision = 14, scale = 2)
    private BigDecimal totalCost = BigDecimal.ZERO;

    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(unique = true)
    private String rsvpToken = UUID.randomUUID().toString().replace("-", "");
}
