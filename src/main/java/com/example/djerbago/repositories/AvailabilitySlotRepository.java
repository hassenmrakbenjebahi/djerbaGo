package com.example.djerbago.repositories;

import com.example.djerbago.entities.AvailabilitySlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, Long> {
    List<AvailabilitySlot> findByActivityActivityIdAndDateGreaterThanEqual(Long activityId, LocalDate date);
}
