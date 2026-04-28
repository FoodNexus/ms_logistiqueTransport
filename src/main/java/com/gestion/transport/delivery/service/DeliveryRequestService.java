package com.gestion.transport.delivery.service;

import com.gestion.transport.common.exception.BusinessException;
import com.gestion.transport.common.exception.ResourceNotFoundException;
import com.gestion.transport.delivery.api.dto.AssignTransporterRequest;
import com.gestion.transport.delivery.api.dto.CompanyDecisionRequest;
import com.gestion.transport.delivery.api.dto.DeliveryRequestCreateRequest;
import com.gestion.transport.delivery.api.dto.DeliveryRequestResponse;
import com.gestion.transport.delivery.model.DeliveryRequest;
import com.gestion.transport.delivery.model.DeliveryRequestStatus;
import com.gestion.transport.delivery.repository.DeliveryRequestRepository;
import com.gestion.transport.transporter.model.Transporter;
import com.gestion.transport.transporter.repository.TransporterRepository;
import com.gestion.transport.vehicle.model.Vehicle;
import com.gestion.transport.vehicle.repository.VehicleRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeliveryRequestService {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final TransporterRepository transporterRepository;
    private final VehicleRepository vehicleRepository;
    private final DeliveryRequestConstraintValidator constraintValidator;
    private final DeliveryAssignmentFinalizeHelper finalizeHelper;
    private final DeliveryRequestDtoMapper deliveryRequestDtoMapper;
    private final GeocodingService geocodingService;
    private final com.gestion.transport.vehicle.repository.VehicleUsageRepository vehicleUsageRepository;

    public DeliveryRequestService(
            DeliveryRequestRepository deliveryRequestRepository,
            TransporterRepository transporterRepository,
            VehicleRepository vehicleRepository,
            DeliveryRequestConstraintValidator constraintValidator,
            DeliveryAssignmentFinalizeHelper finalizeHelper,
            DeliveryRequestDtoMapper deliveryRequestDtoMapper,
            GeocodingService geocodingService,
            com.gestion.transport.vehicle.repository.VehicleUsageRepository vehicleUsageRepository
    ) {
        this.deliveryRequestRepository = deliveryRequestRepository;
        this.transporterRepository = transporterRepository;
        this.vehicleRepository = vehicleRepository;
        this.constraintValidator = constraintValidator;
        this.finalizeHelper = finalizeHelper;
        this.deliveryRequestDtoMapper = deliveryRequestDtoMapper;
        this.geocodingService = geocodingService;
        this.vehicleUsageRepository = vehicleUsageRepository;
    }

    @Transactional
    public DeliveryRequestResponse create(DeliveryRequestCreateRequest request) {
        constraintValidator.validateDonorWindows(
                request.getRequestedPickupStart(),
                request.getRequestedPickupEnd(),
                request.getRequestedDeliveryStart(),
                request.getRequestedDeliveryEnd());

        DeliveryRequest entity = new DeliveryRequest();
        mapCreateToEntity(request, entity);

        // Geocode Pickup Address
        if (request.getPickupLatitude() != null && request.getPickupLongitude() != null) {
            entity.setPickupLatitude(request.getPickupLatitude());
            entity.setPickupLongitude(request.getPickupLongitude());
        } else {
            GeocodingService.Coordinates pickupCoords = geocodingService.geocode(request.getPickupAddress());
            entity.setPickupLatitude(pickupCoords.lat());
            entity.setPickupLongitude(pickupCoords.lon());
        }

        // Geocode Delivery Address
        if (request.getDeliveryLatitude() != null && request.getDeliveryLongitude() != null) {
            entity.setDeliveryLatitude(request.getDeliveryLatitude());
            entity.setDeliveryLongitude(request.getDeliveryLongitude());
        } else {
            GeocodingService.Coordinates deliveryCoords = geocodingService.geocode(request.getDeliveryAddress());
            entity.setDeliveryLatitude(deliveryCoords.lat());
            entity.setDeliveryLongitude(deliveryCoords.lon());
        }

        entity.setStatus(DeliveryRequestStatus.PENDING_COMPANY_DECISION);
        entity.setPlannedPickupTime(null);
        entity.setPlannedDeliveryTime(null);
        entity.setAssignedVehicleId(null);
        return deliveryRequestDtoMapper.toResponse(deliveryRequestRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<DeliveryRequestResponse> listForCompany(Long companyDeliveryId) {
        return deliveryRequestRepository.findByCompanyDeliveryId(companyDeliveryId).stream()
                .map(deliveryRequestDtoMapper::toResponse)
                .toList();
    }

    /**
     * Transporter dashboard: list deliveries assigned to transporter.
     * Note: currently no auth context is wired, so caller supplies transporterId.
     */
    @Transactional(readOnly = true)
    public List<DeliveryRequestResponse> listForTransporter(Long transporterId) {
        if (transporterId == null) {
            throw new BusinessException("transporterId is required.");
        }
        return deliveryRequestRepository.findByAssignedTransporterId(transporterId).stream()
                .filter(dr -> Objects.equals(dr.getAssignedTransporterId(), transporterId))
                .map(deliveryRequestDtoMapper::toResponse)
                .toList();
    }

    @Transactional
    public DeliveryRequestResponse accept(Long deliveryRequestId, Long companyDeliveryId) {
        DeliveryRequest entity = findOrThrow(deliveryRequestId);
        validateCompany(entity, companyDeliveryId);
        ensureDecisionAllowed(entity);

        entity.setStatus(DeliveryRequestStatus.ACCEPTED_BY_COMPANY);
        entity.setCompanyDecisionReason(null);
        entity.setCompanyDecisionAt(LocalDateTime.now());
        entity.setAssignedTransporterId(null);
        entity.setAssignedVehicleId(null);
        entity.setPlannedPickupTime(null);
        entity.setPlannedDeliveryTime(null);
        return deliveryRequestDtoMapper.toResponse(deliveryRequestRepository.save(entity));
    }

    @Transactional
    public DeliveryRequestResponse decline(Long deliveryRequestId, Long companyDeliveryId, CompanyDecisionRequest request) {
        DeliveryRequest entity = findOrThrow(deliveryRequestId);
        validateCompany(entity, companyDeliveryId);
        ensureDecisionAllowed(entity);

        if (request == null || request.getReason() == null || request.getReason().trim().isEmpty()) {
            throw new BusinessException("Reason is required to decline a delivery request.");
        }

        entity.setStatus(DeliveryRequestStatus.DECLINED_BY_COMPANY);
        entity.setCompanyDecisionReason(request.getReason().trim());
        entity.setCompanyDecisionAt(LocalDateTime.now());
        entity.setAssignedTransporterId(null);
        entity.setAssignedVehicleId(null);
        entity.setPlannedPickupTime(null);
        entity.setPlannedDeliveryTime(null);
        return deliveryRequestDtoMapper.toResponse(deliveryRequestRepository.save(entity));
    }

    @Transactional
    public DeliveryRequestResponse assignTransporter(
            Long deliveryRequestId,
            Long companyDeliveryId,
            AssignTransporterRequest request
    ) {
        DeliveryRequest entity = findOrThrow(deliveryRequestId);
        validateCompany(entity, companyDeliveryId);

        if (entity.getStatus() != DeliveryRequestStatus.ACCEPTED_BY_COMPANY
                && entity.getStatus() != DeliveryRequestStatus.ASSIGNED_TO_TRANSPORTER) {
            throw new BusinessException("Transporter can only be assigned after company acceptance.");
        }

        constraintValidator.validatePlannedAgainstRequest(
                entity, request.getPlannedPickupTime(), request.getPlannedDeliveryTime());

        Transporter transporter = transporterRepository
                .findByIdAndCompanyDeliveryId(request.getTransporterId(), companyDeliveryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transporter not found with id " + request.getTransporterId()
                                + " for company " + companyDeliveryId));

        if (!transporter.isActive()) {
            throw new BusinessException("Selected transporter is inactive.");
        }

        List<DeliveryRequest> held = finalizeHelper.loadResourceHeldDeliveries(companyDeliveryId);
        if (DeliveryScheduleConflict.transporterHasOverlap(
                held,
                transporter.getId(),
                request.getPlannedPickupTime(),
                request.getPlannedDeliveryTime(),
                entity.getId())) {
            throw new BusinessException("Transporter has a conflicting delivery in this time window.");
        }

        Long vehicleId = request.getVehicleId();
        if (vehicleId != null) {
            Vehicle vehicle = vehicleRepository
                    .findByIdAndCompanyDeliveryId(vehicleId, companyDeliveryId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Vehicle not found with id " + vehicleId + " for company " + companyDeliveryId));
            if (!vehicle.isActive()) {
                throw new BusinessException("Selected vehicle is inactive.");
            }
            if (vehicle.getMaxWeightKg() == null
                    || vehicle.getMaxWeightKg().compareTo(entity.getWeightKg()) < 0) {
                throw new BusinessException("Vehicle capacity is insufficient for this delivery weight.");
            }
            if (DeliveryScheduleConflict.vehicleHasOverlap(
                    held,
                    vehicleId,
                    request.getPlannedPickupTime(),
                    request.getPlannedDeliveryTime(),
                    entity.getId())) {
                throw new BusinessException("Vehicle has a conflicting delivery in this time window.");
            }
        }

        DeliveryRequest saved =
                finalizeHelper.finalizeAssignment(
                        entity,
                        transporter.getId(),
                        vehicleId,
                        request.getPlannedPickupTime(),
                        request.getPlannedDeliveryTime());

        vehicleUsageRepository.deleteByDeliveryRequestId(entity.getId());
        com.gestion.transport.vehicle.model.VehicleUsage usage = new com.gestion.transport.vehicle.model.VehicleUsage(
                vehicleId,
                transporter.getId(),
                entity.getId(),
                request.getPlannedPickupTime(),
                request.getPlannedDeliveryTime()
        );
        vehicleUsageRepository.save(usage);

        return deliveryRequestDtoMapper.toResponse(saved);
    }

    private DeliveryRequest findOrThrow(Long id) {
        return deliveryRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery request not found with id: " + id));
    }

    private void validateCompany(DeliveryRequest entity, Long companyDeliveryId) {
        if (!entity.getCompanyDeliveryId().equals(companyDeliveryId)) {
            throw new BusinessException("This delivery request does not belong to companyDeliveryId " + companyDeliveryId);
        }
    }

    private void ensureDecisionAllowed(DeliveryRequest entity) {
        if (entity.getStatus() != DeliveryRequestStatus.PENDING_COMPANY_DECISION) {
            throw new BusinessException(
                    "Delivery request cannot be accepted or declined in current status: " + entity.getStatus());
        }
    }

    private void mapCreateToEntity(DeliveryRequestCreateRequest request, DeliveryRequest entity) {
        entity.setBatchId(request.getBatchId());
        entity.setCompanyDeliveryId(request.getCompanyDeliveryId());
        entity.setDonorId(request.getDonorId());
        entity.setReceiverId(request.getReceiverId());
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setWeightKg(request.getWeightKg());
        entity.setPickupAddress(request.getPickupAddress());
        entity.setDeliveryAddress(request.getDeliveryAddress());
        entity.setRequestedPickupStart(request.getRequestedPickupStart());
        entity.setRequestedPickupEnd(request.getRequestedPickupEnd());
        entity.setRequestedDeliveryStart(request.getRequestedDeliveryStart());
        entity.setRequestedDeliveryEnd(request.getRequestedDeliveryEnd());
        entity.setUrgency(request.getUrgency());
    }
}
