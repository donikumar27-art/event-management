package com.project.eventmanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "venues")
@Getter @Setter
public class Venue {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Venue name is required")
    @Column(nullable = false)
    private String name;

    private String city;
    private String address;

    @Min(value = 1, message = "Capacity must be at least 1")
    private int capacity;

    @NotNull(message = "Price per day is required")
    @Positive(message = "Price must be greater than 0")
    @Column(precision = 12, scale = 2)
    private BigDecimal pricePerDay;

    @Column(length = 1000)
    private String description;

    private boolean active = true;
}
