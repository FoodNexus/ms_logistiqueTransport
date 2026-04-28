package com.gestion.transport.delivery.service;

import com.gestion.transport.common.exception.BusinessException;
import com.gestion.transport.delivery.model.DeliveryRequest;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class DeliveryRequestConstraintValidator {

    public void validateDonorWindows(
            LocalDateTime requestedPickupStart,
            LocalDateTime requestedPickupEnd,
            LocalDateTime requestedDeliveryStart,
            LocalDateTime requestedDeliveryEnd
    ) {
        if (requestedPickupStart.isAfter(requestedPickupEnd)) {
            throw new BusinessException("requestedPickupStart must be before or equal to requestedPickupEnd.");
        }
        if (requestedDeliveryEnd.isBefore(requestedPickupStart)) {
            throw new BusinessException("requestedDeliveryEnd must be on or after requestedPickupStart.");
        }
        if (requestedDeliveryStart != null) {
            if (requestedDeliveryStart.isAfter(requestedDeliveryEnd)) {
                throw new BusinessException(
                        "requestedDeliveryStart must be before or equal to requestedDeliveryEnd.");
            }
        }
    }

    public void validatePlannedAgainstRequest(DeliveryRequest entity, LocalDateTime plannedPickup, LocalDateTime plannedDelivery) {
        if (plannedPickup.isBefore(entity.getRequestedPickupStart())
                || plannedPickup.isAfter(entity.getRequestedPickupEnd())) {
            throw new BusinessException(
                    "plannedPickupTime must fall within the donor's requested pickup window.");
        }
        if (!plannedDelivery.isAfter(plannedPickup)) {
            throw new BusinessException("plannedDeliveryTime must be after plannedPickupTime.");
        }
    }
}
