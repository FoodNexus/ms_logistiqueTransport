package com.gestion.transport.delivery.api.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Pickup coordinates are used only for distance scoring (vehicle position → pickup point).
 */
public class AutoAssignDeliveryRequest {

    @NotNull
    private LocalDateTime plannedPickupTime;

    @NotNull
    private LocalDateTime plannedDeliveryTime;

    private Double pickupLatitude;

    private Double pickupLongitude;

    public LocalDateTime getPlannedPickupTime() {
        return plannedPickupTime;
    }

    public void setPlannedPickupTime(LocalDateTime plannedPickupTime) {
        this.plannedPickupTime = plannedPickupTime;
    }

    public LocalDateTime getPlannedDeliveryTime() {
        return plannedDeliveryTime;
    }

    public void setPlannedDeliveryTime(LocalDateTime plannedDeliveryTime) {
        this.plannedDeliveryTime = plannedDeliveryTime;
    }

    public Double getPickupLatitude() {
        return pickupLatitude;
    }

    public void setPickupLatitude(Double pickupLatitude) {
        this.pickupLatitude = pickupLatitude;
    }

    public Double getPickupLongitude() {
        return pickupLongitude;
    }

    public void setPickupLongitude(Double pickupLongitude) {
        this.pickupLongitude = pickupLongitude;
    }
}
