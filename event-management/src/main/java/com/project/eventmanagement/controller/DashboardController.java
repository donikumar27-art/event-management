package com.project.eventmanagement.controller;

import com.project.eventmanagement.model.Event;
import com.project.eventmanagement.repository.GuestRepository;
import com.project.eventmanagement.repository.UserRepository;
import com.project.eventmanagement.repository.VenueRepository;
import com.project.eventmanagement.service.EventService;
import com.project.eventmanagement.service.Roles;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final EventService eventService;
    private final GuestRepository guestRepository;
    private final UserRepository userRepository;
    private final VenueRepository venueRepository;

    public DashboardController(EventService eventService, GuestRepository guestRepository,
                               UserRepository userRepository, VenueRepository venueRepository) {
        this.eventService = eventService;
        this.guestRepository = guestRepository;
        this.userRepository = userRepository;
        this.venueRepository = venueRepository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {
        List<Event> events = eventService.listFor(auth);
        LocalDateTime now = LocalDateTime.now();

        List<Event> upcoming = events.stream()
                .filter(e -> ("CONFIRMED".equals(e.getStatus()) || "REQUESTED".equals(e.getStatus()))
                        && e.getEndTime().isAfter(now))
                .sorted(Comparator.comparing(Event::getStartTime))
                .limit(5).toList();

        BigDecimal paid = events.stream()
                .filter(e -> "PAID".equals(e.getPaymentStatus()) && !"CANCELLED".equals(e.getStatus()))
                .map(Event::getTotalCost).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal due = events.stream()
                .filter(e -> "UNPAID".equals(e.getPaymentStatus())
                        && ("CONFIRMED".equals(e.getStatus()) || "COMPLETED".equals(e.getStatus())))
                .map(Event::getTotalCost).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("Events", events.size());
        stats.put("Awaiting approval", events.stream().filter(e -> "REQUESTED".equals(e.getStatus())).count());
        stats.put("Confirmed", events.stream().filter(e -> "CONFIRMED".equals(e.getStatus())).count());
        stats.put("Completed", events.stream().filter(e -> "COMPLETED".equals(e.getStatus())).count());
        stats.put("Guests on lists", events.stream().mapToLong(guestRepository::countByEvent).sum());
        stats.put("Paid (INR)", paid);
        stats.put("Payment due (INR)", due);
        if (Roles.has(auth, "ADMIN")) {
            stats.put("Venues", venueRepository.count());
            stats.put("Users", userRepository.count());
        }
        model.addAttribute("stats", stats);
        model.addAttribute("upcoming", upcoming);
        return "dashboard";
    }
}
