package com.alvexo.adminportal.repository;

import com.alvexo.adminportal.entity.BookingCancellation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookingCancellationRepository extends JpaRepository<BookingCancellation, Long> {

    List<BookingCancellation> findByBookingIdIn(Collection<Long> bookingIds);

    Optional<BookingCancellation> findByBookingId(Long bookingId);
}
