package com.alvexo.adminportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

/**
 * Read-only view of the booking API's {@code booking_cancellations} table: the Cancellation ID and whether the
 * cancellation was eligible for a refund. The admin portal never writes this table.
 */
@Entity
@Immutable
@Table(name = "booking_cancellations")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingCancellation {

    @Id
    private Long id;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    /** e.g. CXL-20261207-000123. */
    @Column(name = "cancellation_reference")
    private String cancellationReference;

    @Column(name = "refund_eligible", nullable = false)
    private Boolean refundEligible;

    /** RIDER, WORKSHOP or SYSTEM. */
    @Column(name = "cancelled_by", nullable = false)
    private String cancelledBy;

    @Column(name = "reason")
    private String reason;

    @Column(name = "eligibility_result")
    private String eligibilityResult;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /** ELIGIBLE (refund triggered) or INELIGIBLE (no refund; payment stays PAID). */
    public String cancellationType() {
        return Boolean.TRUE.equals(refundEligible) ? "ELIGIBLE" : "INELIGIBLE";
    }
}
