package com.project.eventmanagement.controller;

import com.project.eventmanagement.model.Event;
import com.project.eventmanagement.service.Csv;
import com.project.eventmanagement.service.EventService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final EventService eventService;

    public ReportController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public String reports(Model model, Authentication auth) {
        List<Event> events = eventService.listFor(auth);
        List<Event> active = events.stream().filter(e -> !"CANCELLED".equals(e.getStatus())).toList();

        Map<String, Long> byStatus = events.stream()
                .collect(Collectors.groupingBy(Event::getStatus, TreeMap::new, Collectors.counting()));
        Map<String, Long> byType = events.stream()
                .collect(Collectors.groupingBy(e -> e.getEventType() == null ? "Other" : e.getEventType(),
                        TreeMap::new, Collectors.counting()));
        Map<String, Long> bookingsByVenue = active.stream()
                .collect(Collectors.groupingBy(e -> e.getVenue().getName(), TreeMap::new, Collectors.counting()));
        Map<String, BigDecimal> valueByVenue = active.stream()
                .collect(Collectors.groupingBy(e -> e.getVenue().getName(), TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Event::getTotalCost, BigDecimal::add)));

        model.addAttribute("byStatus", byStatus);
        model.addAttribute("byType", byType);
        model.addAttribute("bookingsByVenue", bookingsByVenue);
        model.addAttribute("valueByVenue", valueByVenue);
        model.addAttribute("venueCostTotal", active.stream().map(Event::getVenueCost).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("cateringCostTotal", active.stream().map(Event::getCateringCost).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("paidTotal", active.stream().filter(e -> "PAID".equals(e.getPaymentStatus()))
                .map(Event::getTotalCost).reduce(BigDecimal.ZERO, BigDecimal::add));
        return "reports";
    }

    @GetMapping("/events.csv")
    public ResponseEntity<byte[]> csv(Authentication auth) {
        StringBuilder sb = new StringBuilder(Csv.row("Title", "Type", "Client", "Venue", "Start", "End",
                "Expected guests", "Status", "Payment", "Venue cost", "Catering cost", "Total"));
        for (Event e : eventService.listFor(auth)) {
            sb.append(Csv.row(e.getTitle(), e.getEventType(), e.getClient().getFullName(), e.getVenue().getName(),
                    e.getStartTime(), e.getEndTime(), e.getExpectedGuests(), e.getStatus(), e.getPaymentStatus(),
                    e.getVenueCost(), e.getCateringCost(), e.getTotalCost()));
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=events-report.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }
}
