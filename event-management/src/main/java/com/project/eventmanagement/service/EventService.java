package com.project.eventmanagement.service;

import com.project.eventmanagement.dto.EventForm;
import com.project.eventmanagement.model.*;
import com.project.eventmanagement.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@Service
public class EventService {

    public static final List<String> TYPES =
            List.of("Wedding", "Birthday", "Corporate", "Conference", "Concert", "Party", "Other");

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final UserRepository userRepository;
    private final EventCateringRepository cateringRepository;
    private final GuestRepository guestRepository;
    private final ScheduleItemRepository scheduleRepository;

    public EventService(EventRepository eventRepository, VenueRepository venueRepository,
                        UserRepository userRepository, EventCateringRepository cateringRepository,
                        GuestRepository guestRepository, ScheduleItemRepository scheduleRepository) {
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.userRepository = userRepository;
        this.cateringRepository = cateringRepository;
        this.guestRepository = guestRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public User currentUser(Authentication a) {
        return userRepository.findByUsername(a.getName()).orElseThrow();
    }

    public boolean isStaff(Authentication a) {
        return Roles.has(a, "ADMIN") || Roles.has(a, "ORGANIZER");
    }

    public List<Event> listFor(Authentication a) {
        List<Event> list;
        if (Roles.has(a, "ADMIN")) {
            list = eventRepository.findAll();
        } else if (Roles.has(a, "ORGANIZER")) {
            list = eventRepository.findByOrganizerOrOrganizerIsNull(currentUser(a));
        } else {
            list = eventRepository.findByClient(currentUser(a));
        }
        return list.stream().sorted(Comparator.comparing(Event::getStartTime).reversed()).toList();
    }

    public boolean canAccess(Event e, Authentication a) {
        if (Roles.has(a, "ADMIN")) return true;
        if (Roles.has(a, "ORGANIZER")) {
            return e.getOrganizer() == null || e.getOrganizer().getUsername().equals(a.getName());
        }
        return e.getClient().getUsername().equals(a.getName());
    }

    public Event getAllowed(Long id, Authentication a) {
        Event e = eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        if (!canAccess(e, a)) throw new AccessDeniedException("Not allowed");
        return e;
    }

    public void ensureOpen(Event e) {
        if ("CANCELLED".equals(e.getStatus()) || "COMPLETED".equals(e.getStatus())) {
            throw new IllegalArgumentException("This event is " + e.getStatus().toLowerCase() + " and can no longer be changed");
        }
    }

    public EventForm toForm(Event e) {
        EventForm f = new EventForm();
        f.setId(e.getId());
        f.setTitle(e.getTitle());
        f.setEventType(e.getEventType());
        f.setDescription(e.getDescription());
        f.setVenueId(e.getVenue().getId());
        f.setClientId(e.getClient().getId());
        f.setStartTime(e.getStartTime());
        f.setEndTime(e.getEndTime());
        f.setExpectedGuests(e.getExpectedGuests());
        return f;
    }

    @Transactional
    public Event save(EventForm f, Authentication a) {
        Venue venue = venueRepository.findById(f.getVenueId())
                .orElseThrow(() -> new IllegalArgumentException("Venue not found"));
        if (!venue.isActive()) throw new IllegalArgumentException("This venue is not open for booking");
        if (!f.getEndTime().isAfter(f.getStartTime())) {
            throw new IllegalArgumentException("End time must be after the start time");
        }
        if (f.getId() == null && f.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Start time must be in the future");
        }
        if (f.getExpectedGuests() > venue.getCapacity()) {
            throw new IllegalArgumentException("Expected guests exceed the venue capacity of " + venue.getCapacity());
        }

        boolean staff = isStaff(a);
        Event e;
        if (f.getId() == null) {
            e = new Event();
            if (staff) {
                if (f.getClientId() == null) throw new IllegalArgumentException("Select a client");
                e.setClient(userRepository.findById(f.getClientId())
                        .filter(u -> "CLIENT".equals(u.getRole()))
                        .orElseThrow(() -> new IllegalArgumentException("Client not found")));
                if (Roles.has(a, "ORGANIZER")) e.setOrganizer(currentUser(a));
                e.setStatus("CONFIRMED");
            } else {
                e.setClient(currentUser(a));
                e.setStatus("REQUESTED");
            }
        } else {
            e = getAllowed(f.getId(), a);
            ensureOpen(e);
            if (!staff && !"REQUESTED".equals(e.getStatus())) {
                throw new IllegalArgumentException("Only requested events can be edited. Contact your organizer.");
            }
        }

        List<Event> conflicts = eventRepository.findConflicts(
                venue.getId(), f.getStartTime(), f.getEndTime(), e.getId() == null ? -1L : e.getId());
        if (!conflicts.isEmpty()) {
            Event c = conflicts.get(0);
            throw new IllegalArgumentException("The venue is already booked from "
                    + c.getStartTime().format(FMT) + " to " + c.getEndTime().format(FMT));
        }

        e.setTitle(f.getTitle().trim());
        e.setEventType(f.getEventType());
        e.setDescription(f.getDescription());
        e.setVenue(venue);
        e.setStartTime(f.getStartTime());
        e.setEndTime(f.getEndTime());
        e.setExpectedGuests(f.getExpectedGuests());
        e.setVenueCost(PricingCalculator.venueCost(venue.getPricePerDay(), f.getStartTime(), f.getEndTime()));
        BigDecimal catering = BigDecimal.ZERO;
        if (e.getId() != null) {
            for (EventCatering ec : cateringRepository.findByEvent(e)) catering = catering.add(ec.getSubtotal());
        }
        e.setCateringCost(catering);
        e.setTotalCost(e.getVenueCost().add(catering));
        return eventRepository.save(e);
    }

    @Transactional
    public void changeStatus(Long id, String target, Authentication a) {
        Event e = getAllowed(id, a);
        ensureOpen(e);
        boolean staff = isStaff(a);
        switch (target) {
            case "CONFIRMED" -> {
                if (!staff) throw new AccessDeniedException("Only staff can confirm events");
                if (!"REQUESTED".equals(e.getStatus())) throw new IllegalArgumentException("Only requested events can be confirmed");
                if (!eventRepository.findConflicts(e.getVenue().getId(), e.getStartTime(), e.getEndTime(), e.getId()).isEmpty()) {
                    throw new IllegalArgumentException("Another booking now overlaps this event at the venue");
                }
                if (Roles.has(a, "ORGANIZER") && e.getOrganizer() == null) e.setOrganizer(currentUser(a));
            }
            case "COMPLETED" -> {
                if (!staff) throw new AccessDeniedException("Only staff can complete events");
                if (!"CONFIRMED".equals(e.getStatus())) throw new IllegalArgumentException("Only confirmed events can be completed");
            }
            case "CANCELLED" -> { }
            default -> throw new IllegalArgumentException("Unknown status");
        }
        e.setStatus(target);
    }

    @Transactional
    public void assignOrganizer(Long id, Long organizerId, Authentication a) {
        Event e = getAllowed(id, a);
        if (organizerId == null) {
            e.setOrganizer(null);
            return;
        }
        e.setOrganizer(userRepository.findById(organizerId)
                .filter(u -> "ORGANIZER".equals(u.getRole()))
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found")));
    }

    @Transactional
    public void togglePaid(Long id, Authentication a) {
        Event e = getAllowed(id, a);
        if ("CANCELLED".equals(e.getStatus())) throw new IllegalArgumentException("A cancelled event cannot be paid");
        e.setPaymentStatus("PAID".equals(e.getPaymentStatus()) ? "UNPAID" : "PAID");
    }

    @Transactional
    public void delete(Long id) {
        Event e = eventRepository.findById(id).orElseThrow();
        guestRepository.deleteAll(guestRepository.findByEvent(e));
        cateringRepository.deleteAll(cateringRepository.findByEvent(e));
        scheduleRepository.deleteAll(scheduleRepository.findByEventOrderByStartTime(e));
        eventRepository.delete(e);
    }
}
