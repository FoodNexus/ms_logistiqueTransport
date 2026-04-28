package com.gestion.transport.vehicle.service;

import com.gestion.transport.common.exception.ResourceNotFoundException;
import com.gestion.transport.delivery.repository.DeliveryRequestRepository;
import com.gestion.transport.delivery.service.SchedulingStatusCalculator;
import com.gestion.transport.vehicle.api.dto.VehicleRequest;
import com.gestion.transport.vehicle.api.dto.VehicleResponse;
import com.gestion.transport.vehicle.model.Vehicle;
import com.gestion.transport.vehicle.model.VehicleStatus;
import com.gestion.transport.vehicle.repository.VehicleRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;

    public VehicleService(
            VehicleRepository vehicleRepository,
            DeliveryRequestRepository deliveryRequestRepository
    ) {
        this.vehicleRepository = vehicleRepository;
        this.deliveryRequestRepository = deliveryRequestRepository;
    }

    @Transactional
    public VehicleResponse create(Long companyDeliveryId, VehicleRequest request) {
        Vehicle entity = new Vehicle();
        entity.setCompanyDeliveryId(companyDeliveryId);
        mapRequest(request, entity);
        return toResponse(vehicleRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> list(Long companyDeliveryId) {
        return vehicleRepository.findByCompanyDeliveryIdOrderByIdAsc(companyDeliveryId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VehicleResponse get(Long companyDeliveryId, Long vehicleId) {
        return toResponse(findOwnedOrThrow(companyDeliveryId, vehicleId));
    }

    @Transactional
    public VehicleResponse update(Long companyDeliveryId, Long vehicleId, VehicleRequest request) {
        Vehicle entity = findOwnedOrThrow(companyDeliveryId, vehicleId);
        mapRequest(request, entity);
        return toResponse(vehicleRepository.save(entity));
    }

    @Transactional
    public void delete(Long companyDeliveryId, Long vehicleId) {
        Vehicle entity = findOwnedOrThrow(companyDeliveryId, vehicleId);
        vehicleRepository.delete(entity);
    }

    private Vehicle findOwnedOrThrow(Long companyDeliveryId, Long vehicleId) {
        return vehicleRepository
                .findByIdAndCompanyDeliveryId(vehicleId, companyDeliveryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with id " + vehicleId + " for company " + companyDeliveryId));
    }

    private void mapRequest(VehicleRequest request, Vehicle entity) {
        entity.setRegistrationPlate(request.getRegistrationPlate().trim().toUpperCase());
        entity.setLabel(request.getLabel() != null ? request.getLabel().trim() : null);
        entity.setMaxWeightKg(request.getMaxWeightKg());
        entity.setVehicleType(request.getVehicleType() != null ? request.getVehicleType().trim() : null);
        entity.setNotes(request.getNotes() != null ? request.getNotes().trim() : null);
        entity.setActive(Boolean.TRUE.equals(request.getActive()));
        if (request.getStatus() != null) {
            entity.setStatus(request.getStatus());
        } else if (entity.getId() == null) {
            entity.setStatus(VehicleStatus.AVAILABLE);
        }
        entity.setCurrentLatitude(request.getCurrentLatitude());
        entity.setCurrentLongitude(request.getCurrentLongitude());
    }

    private VehicleResponse toResponse(Vehicle entity) {
        VehicleResponse r = new VehicleResponse();
        r.setId(entity.getId());
        r.setCompanyDeliveryId(entity.getCompanyDeliveryId());
        r.setRegistrationPlate(entity.getRegistrationPlate());
        r.setLabel(entity.getLabel());
        r.setMaxWeightKg(entity.getMaxWeightKg());
        r.setVehicleType(entity.getVehicleType());
        r.setNotes(entity.getNotes());
        r.setActive(entity.isActive());
        r.setStatus(entity.getStatus());
        r.setInUseNow(
                SchedulingStatusCalculator.vehicleInUseNow(
                        deliveryRequestRepository.findByCompanyDeliveryId(entity.getCompanyDeliveryId()),
                        entity.getId(),
                        LocalDateTime.now()
                )
        );
        r.setCurrentLatitude(entity.getCurrentLatitude());
        r.setCurrentLongitude(entity.getCurrentLongitude());
        r.setCreatedAt(entity.getCreatedAt());
        r.setUpdatedAt(entity.getUpdatedAt());
        return r;
    }
}
