package com.project.eventmanagement.service;

import com.project.eventmanagement.model.CateringPackage;
import com.project.eventmanagement.model.Event;
import com.project.eventmanagement.model.EventCatering;
import com.project.eventmanagement.repository.CateringPackageRepository;
import com.project.eventmanagement.repository.EventCateringRepository;
import com.project.eventmanagement.repository.EventRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CateringService {

    private final EventCateringRepository eventCateringRepository;
    private final CateringPackageRepository packageRepository;
    private final EventRepository eventRepository;
    private final EventService eventService;

    public CateringService(EventCateringRepository eventCateringRepository, CateringPackageRepository packageRepository,
                           EventRepository eventRepository, EventService eventService) {
        this.eventCateringRepository = eventCateringRepository;
        this.packageRepository = packageRepository;
        this.eventRepository = eventRepository;
        this.eventService = eventService;
    }

    public List<EventCatering> list(Event e) {
        return eventCateringRepository.findByEvent(e);
    }

    @Transactional
    public void add(Long eventId, Long packageId, int servings, Authentication a) {
        Event e = eventService.getAllowed(eventId, a);
        eventService.ensureOpen(e);
        if (servings < 1 || servings > 5000) throw new IllegalArgumentException("Servings must be between 1 and 5000");
        CateringPackage pkg = packageRepository.findById(packageId)
                .filter(CateringPackage::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Catering package not available"));
        EventCatering ec = eventCateringRepository.findByEventAndCateringPackage(e, pkg).orElseGet(() -> {
            EventCatering created = new EventCatering();
            created.setEvent(e);
            created.setCateringPackage(pkg);
            created.setUnitPrice(pkg.getPricePerPerson());
            return created;
        });
        ec.setServings(ec.getServings() + servings);
        eventCateringRepository.save(ec);
        recalc(e);
    }

    @Transactional
    public void remove(Long eventId, Long id, Authentication a) {
        Event e = eventService.getAllowed(eventId, a);
        eventService.ensureOpen(e);
        EventCatering ec = eventCateringRepository.findById(id)
                .filter(x -> x.getEvent().getId().equals(e.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Catering item not found"));
        eventCateringRepository.delete(ec);
        eventCateringRepository.flush();
        recalc(e);
    }

    private void recalc(Event e) {
        eventCateringRepository.flush();
        BigDecimal sum = BigDecimal.ZERO;
        for (EventCatering ec : eventCateringRepository.findByEvent(e)) sum = sum.add(ec.getSubtotal());
        e.setCateringCost(sum);
        e.setTotalCost(e.getVenueCost().add(sum));
        eventRepository.save(e);
    }
}
