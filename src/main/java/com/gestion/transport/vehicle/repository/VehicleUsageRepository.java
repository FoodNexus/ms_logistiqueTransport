package com.gestion.transport.vehicle.repository;

import com.gestion.transport.vehicle.model.VehicleUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VehicleUsageRepository extends JpaRepository<VehicleUsage, Long> {

    @Query("SELECT COUNT(vu) FROM VehicleUsage vu WHERE vu.transporterId = :transporterId")
    long countByTransporterId(@Param("transporterId") Long transporterId);

    void deleteByDeliveryRequestId(Long deliveryRequestId);
}
