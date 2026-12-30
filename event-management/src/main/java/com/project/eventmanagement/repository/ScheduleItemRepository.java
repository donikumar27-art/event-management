package com.project.eventmanagement.repository;

import com.project.eventmanagement.model.Event;
import com.project.eventmanagement.model.ScheduleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ScheduleItemRepository extends JpaRepository<ScheduleItem, Long> {
    List<ScheduleItem> findByEventOrderByStartTime(Event event);
}
