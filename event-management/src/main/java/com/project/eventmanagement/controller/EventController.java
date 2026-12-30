package com.project.eventmanagement.controller;

import com.project.eventmanagement.dto.EventForm;
import com.project.eventmanagement.model.Event;
import com.project.eventmanagement.repository.CateringPackageRepository;
import com.project.eventmanagement.repository.UserRepository;
import com.project.eventmanagement.repository.VenueRepository;
import com.project.eventmanagement.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;
    private final GuestService guestService;
    private final CateringService cateringService;
    private final ScheduleService scheduleService;
    private final VenueRepository venueRepository;
    private final UserRepository userRepository;
    private final CateringPackageRepository packageRepository;

    public EventController(EventService eventService, GuestService guestService, CateringService cateringService,
                           ScheduleService scheduleService, VenueRepository venueRepository,
                           UserRepository userRepository, CateringPackageRepository packageRepository) {
        this.eventService = eventService;
        this.guestService = guestService;
        this.cateringService = cateringService;
        this.scheduleService = scheduleService;
        this.venueRepository = venueRepository;
        this.userRepository = userRepository;
        this.packageRepository = packageRepository;
    }

    @GetMapping
    public String list(Model model, Authentication auth) {
        model.addAttribute("events", eventService.listFor(auth));
        return "events/list";
    }

    @GetMapping("/new")
    public String newForm(Model model, Authentication auth) {
        EventForm form = new EventForm();
        LocalDateTime start = LocalDateTime.now().plusDays(14).withHour(18).withMinute(0).withSecond(0).withNano(0);
        form.setStartTime(start);
        form.setEndTime(start.plusHours(5));
        model.addAttribute("form", form);
        populate(model);
        return "events/form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model, Authentication auth) {
        model.addAttribute("form", eventService.toForm(eventService.getAllowed(id, auth)));
        populate(model);
        return "events/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") EventForm form, BindingResult result,
                       Model model, Authentication auth, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                Event e = eventService.save(form, auth);
                ra.addFlashAttribute("msg", "Event saved: " + e.getTitle());
                return "redirect:/events/" + e.getId();
            } catch (IllegalArgumentException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        populate(model);
        return "events/form";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, Authentication auth) {
        Event e = eventService.getAllowed(id, auth);
        model.addAttribute("event", e);
        model.addAttribute("guests", guestService.list(e));
        model.addAttribute("headcount", guestService.headcount(e));
        model.addAttribute("accepted", guestService.accepted(e));
        model.addAttribute("checkedIn", guestService.checkedIn(e));
        model.addAttribute("caterings", cateringService.list(e));
        model.addAttribute("schedule", scheduleService.list(e));
        model.addAttribute("packages", packageRepository.findByActiveTrue());
        model.addAttribute("organizers", userRepository.findByRole("ORGANIZER"));
        model.addAttribute("rsvpOptions", GuestService.RSVP);
        model.addAttribute("rsvpLink", ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/rsvp/" + e.getRsvpToken()).toUriString());
        return "events/view";
    }

    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        return run(id, ra, () -> eventService.changeStatus(id, "CONFIRMED", auth), "Event confirmed");
    }

    @PostMapping("/{id}/complete")
    public String complete(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        return run(id, ra, () -> eventService.changeStatus(id, "COMPLETED", auth), "Event marked as completed");
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        return run(id, ra, () -> eventService.changeStatus(id, "CANCELLED", auth), "Event cancelled");
    }

    @PostMapping("/{id}/paid")
    public String paid(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        return run(id, ra, () -> eventService.togglePaid(id, auth), "Payment status updated");
    }

    @PostMapping("/{id}/organizer")
    public String organizer(@PathVariable Long id, @RequestParam(required = false) Long organizerId,
                            Authentication auth, RedirectAttributes ra) {
        return run(id, ra, () -> eventService.assignOrganizer(id, organizerId, auth), "Organizer updated");
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        eventService.delete(id);
        ra.addFlashAttribute("msg", "Event deleted");
        return "redirect:/events";
    }

    private String run(Long id, RedirectAttributes ra, Runnable action, String ok) {
        try {
            action.run();
            ra.addFlashAttribute("msg", ok);
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/events/" + id;
    }

    private void populate(Model model) {
        model.addAttribute("venues", venueRepository.findByActiveTrue());
        model.addAttribute("clients", userRepository.findByRole("CLIENT"));
        model.addAttribute("types", EventService.TYPES);
    }
}
