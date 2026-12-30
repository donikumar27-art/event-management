package com.project.eventmanagement.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Getter @Setter
public class EventForm {
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Maximum 120 characters")
    private String title;

    private String eventType;

    @Size(max = 1000, message = "Maximum 1000 characters")
    private String description;

    @NotNull(message = "Select a venue")
    private Long venueId;

    private Long clientId;

    @NotNull(message = "Start time is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime endTime;

    @Min(value = 1, message = "At least 1 guest")
    private int expectedGuests = 50;
}
