package com.project.eventmanagement.repository;

import com.project.eventmanagement.model.Event;
import com.project.eventmanagement.model.User;
import com.project.eventmanagement.model.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByClient(User client);
    List<Event> findByOrganizerOrOrganizerIsNull(User organizer);
    Optional<Event> findByRsvpToken(String token);
    List<Event> findByVenueAndStatusInAndEndTimeAfterOrderByStartTime(Venue venue, Collection<String> statuses, LocalDateTime after);
    boolean existsByVenue(Venue venue);

    @Query("select e from Event e where e.venue.id = :venueId and e.status in ('REQUESTED','CONFIRMED') "
         + "and e.startTime < :end and e.endTime > :start and e.id <> :excludeId")
    List<Event> findConflicts(@Param("venueId") Long venueId, @Param("start") LocalDateTime start,
                              @Param("end") LocalDateTime end, @Param("excludeId") Long excludeId);
}
