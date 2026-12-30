package com.project.eventmanagement.controller;

import com.project.eventmanagement.dto.GuestForm;
import com.project.eventmanagement.model.Event;
import com.project.eventmanagement.service.EventService;
import com.project.eventmanagement.service.GuestService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/events/{eventId}/guests")
public class GuestController {

    private final GuestService guestService;
    private final EventService eventService;

    public GuestController(GuestService guestService, EventService eventService) {
        this.guestService = guestService;
        this.eventService = eventService;
    }

    @PostMapping
    public String add(@PathVariable Long eventId, @ModelAttribute GuestForm form,
                      Authentication auth, RedirectAttributes ra) {
        return run(eventId, ra, () -> guestService.add(eventId, form, auth), "Guest added");
    }

    @PostMapping("/{guestId}/rsvp")
    public String rsvp(@PathVariable Long eventId, @PathVariable Long guestId, @RequestParam String status,
                       Authentication auth, RedirectAttributes ra) {
        return run(eventId, ra, () -> guestService.setRsvp(eventId, guestId, status, auth), "RSVP updated");
    }

    @PostMapping("/{guestId}/checkin")
    public String checkIn(@PathVariable Long eventId, @PathVariable Long guestId,
                          Authentication auth, RedirectAttributes ra) {
        return run(eventId, ra, () -> guestService.toggleCheckIn(eventId, guestId, auth), "Check-in updated");
    }

    @PostMapping("/{guestId}/delete")
    public String delete(@PathVariable Long eventId, @PathVariable Long guestId,
                         Authentication auth, RedirectAttributes ra) {
        return run(eventId, ra, () -> guestService.delete(eventId, guestId, auth), "Guest removed");
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@PathVariable Long eventId, Authentication auth) {
        Event e = eventService.getAllowed(eventId, auth);
        byte[] body = guestService.toCsv(e).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=guests-" + e.getId() + ".csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(body);
    }

    private String run(Long eventId, RedirectAttributes ra, Runnable action, String ok) {
        try {
            action.run();
            ra.addFlashAttribute("msg", ok);
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/events/" + eventId + "#guests";
    }
}
