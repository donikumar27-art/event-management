package com.project.eventmanagement.service;

import com.project.eventmanagement.dto.GuestForm;
import com.project.eventmanagement.model.Event;
import com.project.eventmanagement.model.Guest;
import com.project.eventmanagement.repository.GuestRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class GuestService {

    public static final List<String> RSVP = List.of("INVITED", "ACCEPTED", "DECLINED");

    private final GuestRepository guestRepository;
    private final EventService eventService;

    public GuestService(GuestRepository guestRepository, EventService eventService) {
        this.guestRepository = guestRepository;
        this.eventService = eventService;
    }

    public List<Guest> list(Event e) {
        return guestRepository.findByEvent(e).stream()
                .sorted(Comparator.comparing(Guest::getName, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    /** People expected: everyone who has not declined, plus their plus-ones. */
    public int headcount(Event e) {
        return guestRepository.findByEvent(e).stream()
                .filter(g -> !"DECLINED".equals(g.getRsvpStatus()))
                .mapToInt(g -> 1 + g.getPlusOnes()).sum();
    }

    public int accepted(Event e) {
        return guestRepository.findByEvent(e).stream()
                .filter(g -> "ACCEPTED".equals(g.getRsvpStatus()))
                .mapToInt(g -> 1 + g.getPlusOnes()).sum();
    }

    public int checkedIn(Event e) {
        return guestRepository.findByEvent(e).stream()
                .filter(Guest::isCheckedIn).mapToInt(g -> 1 + g.getPlusOnes()).sum();
    }

    @Transactional
    public void add(Long eventId, GuestForm f, Authentication a) {
        Event e = eventService.getAllowed(eventId, a);
        eventService.ensureOpen(e);
        String name = clean(f.getName());
        if (name.isEmpty()) throw new IllegalArgumentException("Guest name is required");
        String email = clean(f.getEmail());
        if (!email.isEmpty() && !email.contains("@")) throw new IllegalArgumentException("Enter a valid email");
        if (!email.isEmpty() && guestRepository.existsByEventAndEmailIgnoreCase(e, email)) {
            throw new IllegalArgumentException("A guest with this email is already on the list");
        }
        int plus = clamp(f.getPlusOnes());
        ensureCapacity(e, null, plus);

        Guest g = new Guest();
        g.setEvent(e);
        g.setName(name);
        g.setEmail(email.isEmpty() ? null : email);
        g.setPhone(clean(f.getPhone()));
        g.setPlusOnes(plus);
        g.setMealPreference(clean(f.getMealPreference()));
        guestRepository.save(g);
    }

    @Transactional
    public void setRsvp(Long eventId, Long guestId, String status, Authentication a) {
        Event e = eventService.getAllowed(eventId, a);
        eventService.ensureOpen(e);
        if (!RSVP.contains(status)) throw new IllegalArgumentException("Unknown RSVP status");
        Guest g = find(e, guestId);
        if (!"DECLINED".equals(status)) ensureCapacity(e, g.getId(), g.getPlusOnes());
        g.setRsvpStatus(status);
        if ("DECLINED".equals(status)) g.setCheckedIn(false);
    }

    @Transactional
    public void toggleCheckIn(Long eventId, Long guestId, Authentication a) {
        Event e = eventService.getAllowed(eventId, a);
        if (!"CONFIRMED".equals(e.getStatus())) throw new IllegalArgumentException("Check-in is only available for confirmed events");
        Guest g = find(e, guestId);
        if ("DECLINED".equals(g.getRsvpStatus())) throw new IllegalArgumentException("This guest declined the invitation");
        g.setCheckedIn(!g.isCheckedIn());
    }

    @Transactional
    public void delete(Long eventId, Long guestId, Authentication a) {
        Event e = eventService.getAllowed(eventId, a);
        eventService.ensureOpen(e);
        guestRepository.delete(find(e, guestId));
    }

    /** Public RSVP page: a guest answers for themselves, identified by email. */
    @Transactional
    public void selfRsvp(Event e, String name, String email, String phone, String status,
                         int plusOnes, String meal) {
        if (!"CONFIRMED".equals(e.getStatus()) || e.getEndTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("RSVP is closed for this event");
        }
        String n = clean(name);
        String em = clean(email);
        if (n.isEmpty()) throw new IllegalArgumentException("Please enter your name");
        if (em.isEmpty() || !em.contains("@")) throw new IllegalArgumentException("Please enter a valid email");
        if (!"ACCEPTED".equals(status) && !"DECLINED".equals(status)) throw new IllegalArgumentException("Choose your answer");
        int plus = clamp(plusOnes);

        Guest g = guestRepository.findByEventAndEmailIgnoreCase(e, em).orElseGet(() -> {
            Guest created = new Guest();
            created.setEvent(e);
            created.setEmail(em);
            return created;
        });
        if ("ACCEPTED".equals(status)) ensureCapacity(e, g.getId(), plus);
        g.setName(n);
        g.setPhone(clean(phone));
        g.setPlusOnes(plus);
        g.setMealPreference(clean(meal));
        g.setRsvpStatus(status);
        guestRepository.save(g);
    }

    public String toCsv(Event e) {
        StringBuilder sb = new StringBuilder(Csv.row("Name", "Email", "Phone", "Plus ones", "Meal", "RSVP", "Checked in"));
        for (Guest g : list(e)) {
            sb.append(Csv.row(g.getName(), g.getEmail(), g.getPhone(), g.getPlusOnes(),
                    g.getMealPreference(), g.getRsvpStatus(), g.isCheckedIn() ? "Yes" : "No"));
        }
        return sb.toString();
    }

    private void ensureCapacity(Event e, Long excludeGuestId, int plusOnes) {
        int current = guestRepository.findByEvent(e).stream()
                .filter(g -> !"DECLINED".equals(g.getRsvpStatus()))
                .filter(g -> !g.getId().equals(excludeGuestId))
                .mapToInt(g -> 1 + g.getPlusOnes()).sum();
        int capacity = e.getVenue().getCapacity();
        if (current + 1 + plusOnes > capacity) {
            throw new IllegalArgumentException("Venue capacity of " + capacity + " would be exceeded");
        }
    }

    private Guest find(Event e, Long guestId) {
        return guestRepository.findById(guestId)
                .filter(g -> g.getEvent().getId().equals(e.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Guest not found"));
    }

    private static int clamp(int plusOnes) {
        return Math.max(0, Math.min(10, plusOnes));
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
