package com.project.eventmanagement.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "guests")
@Getter @Setter
public class Guest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(nullable = false)
    private String name;

    private String email;
    private String phone;

    private String rsvpStatus = "INVITED";   // INVITED, ACCEPTED, DECLINED
    private int plusOnes;
    private String mealPreference;
    private boolean checkedIn;
}
