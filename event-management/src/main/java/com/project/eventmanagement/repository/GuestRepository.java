package com.project.eventmanagement.repository;

import com.project.eventmanagement.model.Event;
import com.project.eventmanagement.model.Guest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GuestRepository extends JpaRepository<Guest, Long> {
    List<Guest> findByEvent(Event event);
    long countByEvent(Event event);
    boolean existsByEventAndEmailIgnoreCase(Event event, String email);
    Optional<Guest> findByEventAndEmailIgnoreCase(Event event, String email);
}
