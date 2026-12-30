package com.project.eventmanagement.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "event_catering")
@Getter @Setter
public class EventCatering {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @ManyToOne(optional = false)
    @JoinColumn(name = "package_id")
    private CateringPackage cateringPackage;

    private int servings;

    @Column(precision = 12, scale = 2)
    private BigDecimal unitPrice;       // price per person when it was booked

    public BigDecimal getSubtotal() {
        return unitPrice == null ? BigDecimal.ZERO : unitPrice.multiply(BigDecimal.valueOf(servings));
    }
}
