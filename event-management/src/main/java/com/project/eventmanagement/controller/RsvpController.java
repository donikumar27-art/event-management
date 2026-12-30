package com.project.eventmanagement.controller;

import com.project.eventmanagement.model.Event;
import com.project.eventmanagement.repository.EventRepository;
import com.project.eventmanagement.service.GuestService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

/** Public page (no login) that guests use to answer an invitation. */
@Controller
@RequestMapping("/rsvp/{token}")
public class RsvpController {

    private final EventRepository eventRepository;
    private final GuestService guestService;

    public RsvpController(EventRepository eventRepository, GuestService guestService) {
        this.eventRepository = eventRepository;
        this.guestService = guestService;
    }

    @GetMapping
    public String page(@PathVariable String token, Model model) {
        Event e = find(token);
        model.addAttribute("event", e);
        model.addAttribute("open", "CONFIRMED".equals(e.getStatus()) && e.getEndTime().isAfter(LocalDateTime.now()));
        return "rsvp";
    }

    @PostMapping
    public String submit(@PathVariable String token, @RequestParam String name, @RequestParam String email,
                         @RequestParam(required = false) String phone, @RequestParam String status,
                         @RequestParam(defaultValue = "0") int plusOnes,
                         @RequestParam(required = false) String mealPreference, RedirectAttributes ra) {
        Event e = find(token);
        try {
            guestService.selfRsvp(e, name, email, phone, status, plusOnes, mealPreference);
            ra.addFlashAttribute("msg", "Thank you! Your response has been recorded.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/rsvp/" + token;
    }

    private Event find(String token) {
        return eventRepository.findByRsvpToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invitation not found"));
    }
}
