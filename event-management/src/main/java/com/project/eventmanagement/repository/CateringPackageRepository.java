package com.project.eventmanagement.repository;

import com.project.eventmanagement.model.CateringPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CateringPackageRepository extends JpaRepository<CateringPackage, Long> {
    List<CateringPackage> findByActiveTrue();
}
