package com.gestion.transport.delivery.service;

import com.gestion.transport.delivery.model.DeliveryRequest;
import com.gestion.transport.delivery.model.DeliveryRequestStatus;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;

/**
 * Overlap checks for transporter / vehicle scheduling (no route optimization).
 */
public final class DeliveryScheduleConflict {

    /** Required gap between two deliveries for same resource. */
    public static final long BUFFER_MINUTES = 15;

    public static final Set<DeliveryRequestStatus> RESOURCE_HELD_STATUSES = Set.of(
            DeliveryRequestStatus.ASSIGNED_TO_TRANSPORTER,
            DeliveryRequestStatus.PICKED_UP,
            DeliveryRequestStatus.IN_TRANSIT,
            DeliveryRequestStatus.ARRIVED_AT_RECEIVER);

    private DeliveryScheduleConflict() {
    }

    public static boolean intervalsOverlap(
            LocalDateTime startA, LocalDateTime endA, LocalDateTime startB, LocalDateTime endB) {
        return startA.isBefore(endB) && startB.isBefore(endA);
    }

    /**
     * Overlap check with buffer time between deliveries.
     * <p>
     * Conflict if the new interval overlaps the existing interval expanded by BUFFER_MINUTES on both sides,
     * i.e. requires:
     * newStart &gt;= existingEnd + buffer OR newEnd &lt;= existingStart - buffer.
     */
    public static boolean intervalsConflictWithBuffer(
            LocalDateTime newStart,
            LocalDateTime newEnd,
            LocalDateTime existingStart,
            LocalDateTime existingEnd
    ) {
        if (newStart == null || newEnd == null || existingStart == null || existingEnd == null) {
            return false;
        }
        // Normalize precision (DB can truncate nanos; avoid edge mismatches).
        LocalDateTime ns = newStart.truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime ne = newEnd.truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime es = existingStart.truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime ee = existingEnd.truncatedTo(ChronoUnit.SECONDS);

        LocalDateTime bufferedStart = es.minusMinutes(BUFFER_MINUTES);
        LocalDateTime bufferedEnd = ee.plusMinutes(BUFFER_MINUTES);
        return intervalsOverlap(ns, ne, bufferedStart, bufferedEnd);
    }

    public static boolean transporterHasOverlap(
            Collection<DeliveryRequest> deliveries,
            Long transporterId,
            LocalDateTime plannedPickup,
            LocalDateTime plannedDelivery,
            Long excludeDeliveryId
    ) {
        for (DeliveryRequest d : deliveries) {
            if (excludeDeliveryId != null && excludeDeliveryId.equals(d.getId())) {
                continue;
            }
            if (d.getStatus() == DeliveryRequestStatus.CANCELLED) {
                continue;
            }
            if (!Objects.equals(transporterId, d.getAssignedTransporterId())) {
                continue;
            }
            if (d.getPlannedPickupTime() == null || d.getPlannedDeliveryTime() == null) {
                continue;
            }
            if (intervalsConflictWithBuffer(
                    plannedPickup, plannedDelivery, d.getPlannedPickupTime(), d.getPlannedDeliveryTime())) {
                return true;
            }
        }
        return false;
    }

    public static boolean vehicleHasOverlap(
            Collection<DeliveryRequest> deliveries,
            Long vehicleId,
            LocalDateTime plannedPickup,
            LocalDateTime plannedDelivery,
            Long excludeDeliveryId
    ) {
        for (DeliveryRequest d : deliveries) {
            if (excludeDeliveryId != null && excludeDeliveryId.equals(d.getId())) {
                continue;
            }
            if (d.getStatus() == DeliveryRequestStatus.CANCELLED) {
                continue;
            }
            if (!Objects.equals(vehicleId, d.getAssignedVehicleId())) {
                continue;
            }
            if (d.getPlannedPickupTime() == null || d.getPlannedDeliveryTime() == null) {
                continue;
            }
            if (intervalsConflictWithBuffer(
                    plannedPickup, plannedDelivery, d.getPlannedPickupTime(), d.getPlannedDeliveryTime())) {
                return true;
            }
        }
        return false;
    }

    public static long countActiveDeliveriesForTransporter(
            Collection<DeliveryRequest> deliveries, Long transporterId, Long excludeDeliveryId) {
        return deliveries.stream()
                .filter(d -> excludeDeliveryId == null || !excludeDeliveryId.equals(d.getId()))
                .filter(d -> d.getStatus() != DeliveryRequestStatus.CANCELLED)
                .filter(d -> Objects.equals(transporterId, d.getAssignedTransporterId()))
                .count();
    }
}
