package com.gestion.transport.delivery.service;

import com.gestion.transport.delivery.api.dto.DeliveryRequestResponse;
import com.gestion.transport.delivery.model.DeliveryRequest;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class DeliveryRequestDtoMapper {

    public DeliveryRequestResponse toResponse(DeliveryRequest entity) {
        DeliveryRequestResponse response = new DeliveryRequestResponse();
        response.setId(entity.getId());
        response.setBatchId(entity.getBatchId());
        response.setCompanyDeliveryId(entity.getCompanyDeliveryId());
        response.setDonorId(entity.getDonorId());
        response.setReceiverId(entity.getReceiverId());
        response.setTitle(entity.getTitle());
        response.setDescription(entity.getDescription());
        response.setWeightKg(entity.getWeightKg());
        response.setPickupAddress(entity.getPickupAddress());
        response.setPickupLatitude(entity.getPickupLatitude());
        response.setPickupLongitude(entity.getPickupLongitude());
        response.setDeliveryAddress(entity.getDeliveryAddress());
        response.setDeliveryLatitude(entity.getDeliveryLatitude());
        response.setDeliveryLongitude(entity.getDeliveryLongitude());
        response.setRequestedPickupStart(entity.getRequestedPickupStart());
        response.setRequestedPickupEnd(entity.getRequestedPickupEnd());
        response.setRequestedDeliveryStart(entity.getRequestedDeliveryStart());
        response.setRequestedDeliveryEnd(entity.getRequestedDeliveryEnd());
        response.setUrgency(entity.getUrgency());
        response.setPlannedPickupTime(entity.getPlannedPickupTime());
        response.setPlannedDeliveryTime(entity.getPlannedDeliveryTime());
        response.setStatus(entity.getStatus());
        response.setCompanyDecisionReason(entity.getCompanyDecisionReason());
        response.setCompanyDecisionAt(entity.getCompanyDecisionAt());
        response.setAssignedTransporterId(entity.getAssignedTransporterId());
        response.setAssignedVehicleId(entity.getAssignedVehicleId());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        response.setTimePhase(
                SchedulingStatusCalculator.deliveryPhase(
                        entity.getPlannedPickupTime(),
                        entity.getPlannedDeliveryTime(),
                        LocalDateTime.now()
                )
        );
        return response;
    }
}
