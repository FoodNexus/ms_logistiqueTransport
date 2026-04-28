package com.gestion.transport.delivery.api.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class AssignTransporterRequest {

    @NotNull
    private Long transporterId;

    @NotNull
    private LocalDateTime plannedPickupTime;

    @NotNull
    private LocalDateTime plannedDeliveryTime;

    /** Optional company vehicle; when null, only the transporter is assigned. */
    private Long vehicleId;

    public Long getTransporterId() {
        return transporterId;
    }

    public void setTransporterId(Long transporterId) {
        this.transporterId = transporterId;
    }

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

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }
}
