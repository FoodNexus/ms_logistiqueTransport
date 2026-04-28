package com.gestion.transport.delivery.service;

import com.gestion.transport.delivery.model.DeliveryRequest;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Objects;

public final class SchedulingStatusCalculator {

    private SchedulingStatusCalculator() {
    }

    public static DeliveryTimePhase deliveryPhase(LocalDateTime plannedPickup, LocalDateTime plannedDelivery, LocalDateTime now) {
        if (plannedPickup == null || plannedDelivery == null) {
            return DeliveryTimePhase.UNSCHEDULED;
        }
        if (now.isBefore(plannedPickup)) {
            return DeliveryTimePhase.ASSIGNED;
        }
        if (now.isAfter(plannedDelivery)) {
            return DeliveryTimePhase.COMPLETED;
        }
        return DeliveryTimePhase.IN_PROGRESS;
    }

    public static boolean transporterBusyNow(Collection<DeliveryRequest> deliveries, Long transporterId, LocalDateTime now) {
        if (transporterId == null) return false;
        return deliveries.stream()
                .filter(d -> Objects.equals(transporterId, d.getAssignedTransporterId()))
                .anyMatch(d -> isNowWithinPlannedInterval(d, now));
    }

    public static boolean vehicleInUseNow(Collection<DeliveryRequest> deliveries, Long vehicleId, LocalDateTime now) {
        if (vehicleId == null) return false;
        return deliveries.stream()
                .filter(d -> Objects.equals(vehicleId, d.getAssignedVehicleId()))
                .anyMatch(d -> isNowWithinPlannedInterval(d, now));
    }

    private static boolean isNowWithinPlannedInterval(DeliveryRequest d, LocalDateTime now) {
        if (d.getPlannedPickupTime() == null || d.getPlannedDeliveryTime() == null) return false;
        return (now.isEqual(d.getPlannedPickupTime()) || now.isAfter(d.getPlannedPickupTime()))
                && (now.isEqual(d.getPlannedDeliveryTime()) || now.isBefore(d.getPlannedDeliveryTime()));
    }
}

