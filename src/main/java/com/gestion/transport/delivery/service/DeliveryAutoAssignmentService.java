package com.gestion.transport.delivery.service;

import com.gestion.transport.common.exception.BusinessException;
import com.gestion.transport.common.exception.ResourceNotFoundException;
import com.gestion.transport.common.geo.GeoDistance;
import com.gestion.transport.delivery.api.dto.AutoAssignDeliveryRequest;
import com.gestion.transport.delivery.api.dto.DeliveryRequestResponse;
import com.gestion.transport.delivery.model.DeliveryRequest;
import com.gestion.transport.delivery.model.DeliveryRequestStatus;
import com.gestion.transport.delivery.repository.DeliveryRequestRepository;
import com.gestion.transport.transporter.model.Transporter;
import com.gestion.transport.transporter.repository.TransporterRepository;
import com.gestion.transport.vehicle.model.Vehicle;
import com.gestion.transport.vehicle.model.VehicleUsage;
import com.gestion.transport.vehicle.repository.VehicleRepository;
import com.gestion.transport.vehicle.repository.VehicleUsageRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeliveryAutoAssignmentService {

    private static final double NO_COORDS_DISTANCE_KM = 10_000.0;
    private static final double WORKLOAD_WEIGHT = 2.0;

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final TransporterRepository transporterRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleUsageRepository vehicleUsageRepository;
    private final DeliveryRequestConstraintValidator constraintValidator;
    private final DeliveryAssignmentFinalizeHelper finalizeHelper;
    private final DeliveryRequestDtoMapper deliveryRequestDtoMapper;

    public DeliveryAutoAssignmentService(
            DeliveryRequestRepository deliveryRequestRepository,
            TransporterRepository transporterRepository,
            VehicleRepository vehicleRepository,
            VehicleUsageRepository vehicleUsageRepository,
            DeliveryRequestConstraintValidator constraintValidator,
            DeliveryAssignmentFinalizeHelper finalizeHelper,
            DeliveryRequestDtoMapper deliveryRequestDtoMapper
    ) {
        this.deliveryRequestRepository = deliveryRequestRepository;
        this.transporterRepository = transporterRepository;
        this.vehicleRepository = vehicleRepository;
        this.vehicleUsageRepository = vehicleUsageRepository;
        this.constraintValidator = constraintValidator;
        this.finalizeHelper = finalizeHelper;
        this.deliveryRequestDtoMapper = deliveryRequestDtoMapper;
    }

    /**
     * Picks an available transporter + vehicle pair using distance (primary) and workload scoring,
     * utilizing Database-level filtering for overlapping times,
     * then assigns planned times and marks fleet as busy / in use in VehicleUsage.
     */
    @Transactional
    public DeliveryRequestResponse autoAssign(
            Long deliveryRequestId, Long companyDeliveryId, AutoAssignDeliveryRequest request) {
        DeliveryRequest entity = deliveryRequestRepository
                .findById(deliveryRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery request not found with id: " + deliveryRequestId));

        if (!entity.getCompanyDeliveryId().equals(companyDeliveryId)) {
            throw new BusinessException(
                    "This delivery request does not belong to companyDeliveryId " + companyDeliveryId);
        }

        if (entity.getStatus() != DeliveryRequestStatus.ACCEPTED_BY_COMPANY
                && entity.getStatus() != DeliveryRequestStatus.ASSIGNED_TO_TRANSPORTER) {
            throw new BusinessException(
                    "Automatic assignment requires status ACCEPTED_BY_COMPANY or ASSIGNED_TO_TRANSPORTER.");
        }

        constraintValidator.validatePlannedAgainstRequest(
                entity, request.getPlannedPickupTime(), request.getPlannedDeliveryTime());

        // Delete old usage first so we don't exclude currently assigned resources
        vehicleUsageRepository.deleteByDeliveryRequestId(entity.getId());

        // 1. DB-Level Filtering
        List<Transporter> availableTransporters = transporterRepository.findAvailableInTimeWindow(
                companyDeliveryId, request.getPlannedPickupTime(), request.getPlannedDeliveryTime());

        if (availableTransporters.isEmpty()) {
            throw new BusinessException("NO_AVAILABLE_RESOURCES: No available transporters for the requested time window.");
        }

        List<Vehicle> availableVehicles = vehicleRepository.findAvailableInTimeWindow(
                companyDeliveryId, request.getPlannedPickupTime(), request.getPlannedDeliveryTime(), entity.getWeightKg());

        if (availableVehicles.isEmpty()) {
            throw new BusinessException("NO_AVAILABLE_RESOURCES: No available vehicle with sufficient capacity for the requested time window.");
        }

        double pickLat = request.getPickupLatitude() != null ? request.getPickupLatitude() : (entity.getPickupLatitude() != null ? entity.getPickupLatitude() : 0.0);
        double pickLon = request.getPickupLongitude() != null ? request.getPickupLongitude() : (entity.getPickupLongitude() != null ? entity.getPickupLongitude() : 0.0);

        Transporter bestT = null;
        Vehicle bestV = null;
        double bestScore = Double.MAX_VALUE;

        // 2. In-Memory Scoring
        for (Transporter t : availableTransporters) {
            long workload = vehicleUsageRepository.countByTransporterId(t.getId());

            for (Vehicle v : availableVehicles) {
                double distanceKm;
                if (v.getCurrentLatitude() != null && v.getCurrentLongitude() != null && pickLat != 0.0 && pickLon != 0.0) {
                    distanceKm = GeoDistance.kmBetween(
                            v.getCurrentLatitude(), v.getCurrentLongitude(), pickLat, pickLon);
                } else {
                    distanceKm = NO_COORDS_DISTANCE_KM;
                }

                double score = distanceKm + workload * WORKLOAD_WEIGHT;
                if (score < bestScore) {
                    bestScore = score;
                    bestT = t;
                    bestV = v;
                }
            }
        }

        if (bestT == null || bestV == null) {
            throw new BusinessException(
                    "No transporter + vehicle pair satisfies availability, capacity, and overlap rules.");
        }

        // 3. Persist the VehicleUsage
        VehicleUsage usage = new VehicleUsage(
                bestV.getId(),
                bestT.getId(),
                entity.getId(),
                request.getPlannedPickupTime(),
                request.getPlannedDeliveryTime()
        );
        vehicleUsageRepository.save(usage);

        // 4. Update the DeliveryRequest
        DeliveryRequest saved = finalizeHelper.finalizeAssignment(
                entity,
                bestT.getId(),
                bestV.getId(),
                request.getPlannedPickupTime(),
                request.getPlannedDeliveryTime());

        return deliveryRequestDtoMapper.toResponse(saved);
    }
}
