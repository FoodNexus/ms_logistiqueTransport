package com.gestion.transport.delivery.service;

import com.gestion.transport.delivery.model.DeliveryRequest;
import com.gestion.transport.delivery.model.DeliveryRequestStatus;
import com.gestion.transport.delivery.repository.DeliveryRequestRepository;
import com.gestion.transport.transporter.repository.TransporterRepository;
import com.gestion.transport.vehicle.repository.VehicleRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Persists transporter + vehicle assignment.
 *
 * <p>Important: fleet availability is time-based (calendar logic) and must NOT be stored as
 * permanent BUSY/AVAILABLE flags on transporter/vehicle entities.
 */
@Component
public class DeliveryAssignmentFinalizeHelper {

    private final DeliveryRequestRepository deliveryRequestRepository;

    public DeliveryAssignmentFinalizeHelper(
            DeliveryRequestRepository deliveryRequestRepository,
            TransporterRepository transporterRepository,
            VehicleRepository vehicleRepository
    ) {
        this.deliveryRequestRepository = deliveryRequestRepository;
    }

    @Transactional
    public DeliveryRequest finalizeAssignment(
            DeliveryRequest entity,
            Long newTransporterId,
            Long newVehicleId,
            LocalDateTime plannedPickup,
            LocalDateTime plannedDelivery
    ) {
        entity.setAssignedTransporterId(newTransporterId);
        entity.setAssignedVehicleId(newVehicleId);
        entity.setPlannedPickupTime(plannedPickup);
        entity.setPlannedDeliveryTime(plannedDelivery);
        entity.setStatus(DeliveryRequestStatus.ASSIGNED_TO_TRANSPORTER);

        return deliveryRequestRepository.save(entity);
    }

    /**
     * Deliveries currently holding transporter or vehicle capacity (for scoring / filtering).
     */
    public List<DeliveryRequest> loadResourceHeldDeliveries(Long companyDeliveryId) {
        // We intentionally rely on planned interval times (calendar logic), not on stored BUSY/AVAILABLE flags.
        // Cancelled deliveries are kept out by the status filter in conflict checks.
        return deliveryRequestRepository.findByCompanyDeliveryId(companyDeliveryId);
    }
}
