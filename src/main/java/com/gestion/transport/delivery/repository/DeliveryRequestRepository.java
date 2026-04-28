package com.gestion.transport.delivery.repository;

import com.gestion.transport.delivery.model.DeliveryRequest;
import com.gestion.transport.delivery.model.DeliveryRequestStatus;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryRequestRepository extends JpaRepository<DeliveryRequest, Long> {

    List<DeliveryRequest> findByCompanyDeliveryId(Long companyDeliveryId);

    List<DeliveryRequest> findByAssignedTransporterId(Long assignedTransporterId);

    List<DeliveryRequest> findByCompanyDeliveryIdAndStatusIn(
            Long companyDeliveryId, Collection<DeliveryRequestStatus> statuses);

    long countByAssignedTransporterIdAndIdNotAndStatusIn(
            Long assignedTransporterId, Long id, Collection<DeliveryRequestStatus> statuses);

    long countByAssignedVehicleIdAndIdNotAndStatusIn(
            Long assignedVehicleId, Long id, Collection<DeliveryRequestStatus> statuses);

    List<DeliveryRequest> findByStatusAndPlannedPickupTimeLessThanEqual(
            DeliveryRequestStatus status, java.time.LocalDateTime time);
}
