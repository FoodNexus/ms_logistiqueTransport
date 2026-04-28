package com.gestion.transport.transporter.service;

import com.gestion.transport.common.exception.ResourceNotFoundException;
import com.gestion.transport.delivery.repository.DeliveryRequestRepository;
import com.gestion.transport.delivery.service.SchedulingStatusCalculator;
import com.gestion.transport.transporter.api.dto.TransporterRequest;
import com.gestion.transport.transporter.api.dto.TransporterResponse;
import com.gestion.transport.transporter.model.Transporter;
import com.gestion.transport.transporter.model.TransporterAvailabilityStatus;
import com.gestion.transport.transporter.repository.TransporterRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransporterService {

    private final TransporterRepository transporterRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;

    public TransporterService(
            TransporterRepository transporterRepository,
            DeliveryRequestRepository deliveryRequestRepository
    ) {
        this.transporterRepository = transporterRepository;
        this.deliveryRequestRepository = deliveryRequestRepository;
    }

    @Transactional
    public TransporterResponse create(TransporterRequest request) {
        Transporter entity = new Transporter();
        entity.setCompanyDeliveryId(request.getCompanyDeliveryId());
        mapRequest(request, entity);
        return toResponse(transporterRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<TransporterResponse> list(Long companyDeliveryId) {
        return transporterRepository.findByCompanyDeliveryIdOrderByIdAsc(companyDeliveryId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TransporterResponse get(Long companyDeliveryId, Long transporterId) {
        return toResponse(findOwnedOrThrow(companyDeliveryId, transporterId));
    }

    @Transactional
    public TransporterResponse update(Long transporterId, TransporterRequest request) {
        Transporter entity = findOwnedOrThrow(request.getCompanyDeliveryId(), transporterId);
        mapRequest(request, entity);
        return toResponse(transporterRepository.save(entity));
    }

    @Transactional
    public void delete(Long companyDeliveryId, Long transporterId) {
        Transporter entity = findOwnedOrThrow(companyDeliveryId, transporterId);
        transporterRepository.delete(entity);
    }

    private Transporter findOwnedOrThrow(Long companyDeliveryId, Long transporterId) {
        return transporterRepository
                .findByIdAndCompanyDeliveryId(transporterId, companyDeliveryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transporter not found with id " + transporterId + " for company " + companyDeliveryId));
    }

    private void mapRequest(TransporterRequest request, Transporter entity) {
        entity.setFullName(request.getFullName().trim());
        entity.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        entity.setEmail(request.getEmail() != null ? request.getEmail().trim() : null);
        entity.setNotes(request.getNotes() != null ? request.getNotes().trim() : null);
        entity.setActive(Boolean.TRUE.equals(request.getActive()));
        // Availability is derived from time-based schedules (calendar logic), not stored manually.
        if (entity.getAvailabilityStatus() == null) {
            entity.setAvailabilityStatus(TransporterAvailabilityStatus.AVAILABLE);
        }
    }

    private TransporterResponse toResponse(Transporter entity) {
        TransporterResponse r = new TransporterResponse();
        r.setId(entity.getId());
        r.setCompanyDeliveryId(entity.getCompanyDeliveryId());
        r.setFullName(entity.getFullName());
        r.setPhone(entity.getPhone());
        r.setEmail(entity.getEmail());
        r.setNotes(entity.getNotes());
        r.setActive(entity.isActive());
        r.setAvailabilityStatus(entity.getAvailabilityStatus());
        r.setBusyNow(
                SchedulingStatusCalculator.transporterBusyNow(
                        deliveryRequestRepository.findByCompanyDeliveryId(entity.getCompanyDeliveryId()),
                        entity.getId(),
                        LocalDateTime.now()
                )
        );
        r.setCreatedAt(entity.getCreatedAt());
        r.setUpdatedAt(entity.getUpdatedAt());
        return r;
    }
}
