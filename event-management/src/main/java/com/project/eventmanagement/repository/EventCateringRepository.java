package com.project.eventmanagement.repository;

import com.project.eventmanagement.model.CateringPackage;
import com.project.eventmanagement.model.Event;
import com.project.eventmanagement.model.EventCatering;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EventCateringRepository extends JpaRepository<EventCatering, Long> {
    List<EventCatering> findByEvent(Event event);
    Optional<EventCatering> findByEventAndCateringPackage(Event event, CateringPackage cateringPackage);
}
