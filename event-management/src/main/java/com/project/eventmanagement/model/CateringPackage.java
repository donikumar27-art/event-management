package com.project.eventmanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "catering_packages")
@Getter @Setter
public class CateringPackage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Package name is required")
    @Column(nullable = false)
    private String name;

    private String cuisine;

    @Column(length = 1000)
    private String description;

    @NotNull(message = "Price per person is required")
    @Positive(message = "Price must be greater than 0")
    @Column(precision = 12, scale = 2)
    private BigDecimal pricePerPerson;

    private boolean active = true;
}
