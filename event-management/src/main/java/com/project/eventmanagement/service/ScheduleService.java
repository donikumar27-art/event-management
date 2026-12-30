package com.project.eventmanagement.service;

import com.project.eventmanagement.model.Event;
import com.project.eventmanagement.model.ScheduleItem;
import com.project.eventmanagement.repository.ScheduleItemRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScheduleService {

    private final ScheduleItemRepository repository;
    private final EventService eventService;

    public ScheduleService(ScheduleItemRepository repository, EventService eventService) {
        this.repository = repository;
        this.eventService = eventService;
    }

    public List<ScheduleItem> list(Event e) {
        return repository.findByEventOrderByStartTime(e);
    }

    @Transactional
    public void add(Long eventId, String title, LocalDateTime start, LocalDateTime end,
                    String location, String notes, Authentication a) {
        Event e = eventService.getAllowed(eventId, a);
        eventService.ensureOpen(e);
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Agenda title is required");
        if (!end.isAfter(start)) throw new IllegalArgumentException("End time must be after the start time");
        if (start.isBefore(e.getStartTime()) || end.isAfter(e.getEndTime())) {
            throw new IllegalArgumentException("Agenda items must fall inside the event time");
        }
        ScheduleItem s = new ScheduleItem();
        s.setEvent(e);
        s.setTitle(title.trim());
        s.setStartTime(start);
        s.setEndTime(end);
        s.setLocation(location);
        s.setNotes(notes);
        repository.save(s);
    }

    @Transactional
    public void delete(Long eventId, Long id, Authentication a) {
        Event e = eventService.getAllowed(eventId, a);
        eventService.ensureOpen(e);
        repository.delete(repository.findById(id)
                .filter(s -> s.getEvent().getId().equals(e.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Agenda item not found")));
    }
}
