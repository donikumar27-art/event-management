package com.project.eventmanagement.controller;

import com.project.eventmanagement.model.Venue;
import com.project.eventmanagement.repository.EventRepository;
import com.project.eventmanagement.repository.VenueRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/venues")
public class VenueController {

    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;

    public VenueController(VenueRepository venueRepository, EventRepository eventRepository) {
        this.venueRepository = venueRepository;
        this.eventRepository = eventRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("venues", venueRepository.findAll());
        return "venues/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Venue v = venueRepository.findById(id).orElseThrow();
        model.addAttribute("venue", v);
        model.addAttribute("bookings", eventRepository.findByVenueAndStatusInAndEndTimeAfterOrderByStartTime(
                v, List.of("REQUESTED", "CONFIRMED"), LocalDateTime.now()));
        return "venues/view";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("venue", new Venue());
        return "venues/form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("venue", venueRepository.findById(id).orElseThrow());
        return "venues/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("venue") Venue venue, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) return "venues/form";
        venueRepository.save(venue);
        ra.addFlashAttribute("msg", "Venue saved");
        return "redirect:/venues";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        Venue v = venueRepository.findById(id).orElseThrow();
        if (eventRepository.existsByVenue(v)) {
            ra.addFlashAttribute("err", "This venue has events. Edit it and untick Active instead of deleting.");
        } else {
            venueRepository.delete(v);
            ra.addFlashAttribute("msg", "Venue deleted");
        }
        return "redirect:/venues";
    }
}
