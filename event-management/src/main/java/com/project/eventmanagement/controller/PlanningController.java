package com.project.eventmanagement.controller;

import com.project.eventmanagement.service.CateringService;
import com.project.eventmanagement.service.ScheduleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

/** Catering orders and the agenda of one event. */
@Controller
@RequestMapping("/events/{eventId}")
public class PlanningController {

    private final CateringService cateringService;
    private final ScheduleService scheduleService;

    public PlanningController(CateringService cateringService, ScheduleService scheduleService) {
        this.cateringService = cateringService;
        this.scheduleService = scheduleService;
    }

    @PostMapping("/catering")
    public String addCatering(@PathVariable Long eventId, @RequestParam Long packageId, @RequestParam int servings,
                              Authentication auth, RedirectAttributes ra) {
        return run(eventId, "catering", ra, () -> cateringService.add(eventId, packageId, servings, auth), "Catering added");
    }

    @PostMapping("/catering/{id}/delete")
    public String removeCatering(@PathVariable Long eventId, @PathVariable Long id,
                                 Authentication auth, RedirectAttributes ra) {
        return run(eventId, "catering", ra, () -> cateringService.remove(eventId, id, auth), "Catering removed");
    }

    @PostMapping("/schedule")
    public String addItem(@PathVariable Long eventId, @RequestParam String title,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
                          @RequestParam(required = false) String location,
                          @RequestParam(required = false) String notes,
                          Authentication auth, RedirectAttributes ra) {
        return run(eventId, "schedule", ra,
                () -> scheduleService.add(eventId, title, startTime, endTime, location, notes, auth), "Agenda item added");
    }

    @PostMapping("/schedule/{id}/delete")
    public String removeItem(@PathVariable Long eventId, @PathVariable Long id,
                             Authentication auth, RedirectAttributes ra) {
        return run(eventId, "schedule", ra, () -> scheduleService.delete(eventId, id, auth), "Agenda item removed");
    }

    private String run(Long eventId, String anchor, RedirectAttributes ra, Runnable action, String ok) {
        try {
            action.run();
            ra.addFlashAttribute("msg", ok);
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/events/" + eventId + "#" + anchor;
    }
}
