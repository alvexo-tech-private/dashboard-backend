package com.alvexo.adminportal.repository;

import com.alvexo.adminportal.entity.WorkshopProfile;
import com.alvexo.adminportal.entity.WorkshopStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkshopProfileRepository extends JpaRepository<WorkshopProfile, Long> {

    Optional<WorkshopProfile> findByMechanicId(Long mechanicId);

    long countByStatusAndSuspendedFalse(WorkshopStatus status);

    /**
     * Gives the workshop its permanent 4-digit STATE-WISE code (0001, 0002 … per state, in order of approval) if it
     * has none, and returns it — the first part of every Booking ID, e.g. 0001-KA-0023 (GitHub #37, #88, #134).
     * The numbering is the database function assign_workshop_code (booking API migration 085), shared with the
     * booking API so both approval paths number workshops the same way.
     */
    @org.springframework.data.jpa.repository.Query(value = "SELECT assign_workshop_code(:mechanicId)", nativeQuery = true)
    String assignWorkshopCode(@org.springframework.data.repository.query.Param("mechanicId") Long mechanicId);
}
